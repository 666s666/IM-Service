package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.enums.MsgStatus;
import com.yes.imservice.enums.MsgType;
import com.yes.imservice.enums.WsType;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.ConversationMapper;
import com.yes.imservice.mapper.MessageMapper;
import com.yes.imservice.proj.dto.EditMessageDTO;
import com.yes.imservice.proj.dto.MsgSendDTO;
import com.yes.imservice.proj.dto.ReadReportDTO;
import com.yes.imservice.proj.dto.RecvAckDTO;
import com.yes.imservice.proj.entity.*;
import com.yes.imservice.proj.vo.*;
import com.yes.imservice.service.MemberService;
import com.yes.imservice.service.MessageService;
import com.yes.imservice.service.UserService;
import com.yes.imservice.utils.TimeUtils;
import com.yes.imservice.websocket.MessagePusher;
import com.yes.imservice.websocket.PushRetryQueue;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final String SEQ_KEY = "im:seq:";
    private final long MAX_LENGTH = 2048;
    private final int SUMMARY_MAX = 50;
    private final long RECALL_WINDOW_WS = 2 * 60 * 1000;
    @Autowired
    ConversationMapper conversationMapper;
    @Autowired
    MemberService memberService;
    @Autowired
    StringRedisTemplate stringRedisTemplate;
    @Autowired
    MessagePusher pusher;
    @Autowired
    PushRetryQueue retryQueue;
    @Autowired
    UserService userService;
    @Autowired
    private ObjectMapper mapper;


    @Override

    public MessagePageVO pull(Long userId, Long conversationId, Long cursor, String direction, Integer limit) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) throw new BizException(ErrorCode.NOT_FOUND.getCode(), "会话未发现");

        Member m = memberOf(conversationId, userId);
        if (m == null) throw new BizException(ErrorCode.FORBIDDEN.getCode(), ErrorCode.FORBIDDEN.getMessage());
        boolean forward;
        if (direction == null || direction.isBlank() || direction.equals("forward")) {
            forward = true;
        } else if (direction.equals("backward")) {
            forward = false;
        } else {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());

        }
        int size = Math.min(Math.max(limit, 1), 100);
        long maxSeq = conversation.getLastMsgSeq() == null ? 0 : conversation.getLastMsgSeq();
        boolean hasCursor = cursor != null && cursor != 0;
        long c = hasCursor ? cursor : (forward ? 0L : maxSeq);
        List<Message> rows = forward ? query().eq("conversation_id", conversationId).gt("seq", c)
                .orderByAsc("seq").last("limit " + (size + 1)).list()
                : query().eq("conversation_id", conversationId)
                .lt(hasCursor, "seq", c).le(!hasCursor, "seq", c)
                .orderByDesc("seq").last("limit " + (size + 1)).list();
        boolean hasMore = rows.size() > size;
        List<Message> pageRows = hasMore ? rows.subList(0, size) : rows;
        List<MessageVO> messageVO = pageRows.stream().map(r -> {
            MessageVO ms = new MessageVO();
            BeanUtils.copyProperties(r, ms);
            ms.setMessageId(r.getId());
            ms.setSendTime(TimeUtils.toMillis(r.getCreateTime()));
            return ms;
        }).toList();
        MessagePageVO vo = new MessagePageVO();
        vo.setConversationId(conversationId);
        vo.setDirection(forward ? "forward" : "backward");
        vo.setHasMore(hasMore);
        vo.setMaxSeq(maxSeq);
        vo.setMessages(messageVO);
        return vo;
    }

    private MessageVO toVO(Message m) {
        MessageVO vo = new MessageVO();
        vo.setMessageId(m.getId());
        vo.setConversationId(m.getConversationId());
        vo.setSeq(m.getSeq());
        vo.setSenderId(m.getSenderId());
        vo.setMsgType(m.getMsgType());
        vo.setContent(m.getContent());
        vo.setStatus(m.getStatus());
        vo.setSendTime(TimeUtils.toMillis(m.getCreateTime()));
        return vo;
    }


    public ReadVO read(Long userId, Long conversationId, Long readSeq) {

        if (readSeq == null) throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "readSeq not can null");

        Member user = memberService.query().eq("status", 0).eq("user_id", userId).eq("conversation_id", conversationId).one();
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null)
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_FOUND.getMessage());
        if (user == null) throw new BizException(ErrorCode.FORBIDDEN.getCode(), ErrorCode.FORBIDDEN.getMessage());
        long maxSeq = conversation.getLastMsgSeq();
        long target = Math.clamp(readSeq, 0, maxSeq);
        long oldRead = user.getReadSeq();
        long newRead = Math.max(target, oldRead);
        ReadVO readVO = new ReadVO();
        readVO.setConversationId(conversationId);
        if (newRead <= oldRead) {
            readVO.setReadSeq(oldRead);
            readVO.setUnreadCount(maxSeq - oldRead);
            return readVO;
        }
        boolean advanced = memberService.update(
                Wrappers.<Member>lambdaUpdate().eq(Member::getId, user.getId())
                        .eq(Member::getStatus, 0)
                        .lt(Member::getReadSeq, newRead)
                        .set(Member::getReadSeq, newRead)
        );
        if (!advanced) {
            Member current = memberOf(conversationId, userId);
            if (current == null) throw new BizException(ErrorCode.FORBIDDEN.getCode(), ErrorCode.FORBIDDEN.getMessage());
            readVO.setReadSeq(current.getReadSeq());
            readVO.setUnreadCount(Math.max(0, maxSeq - current.getReadSeq()));
            return readVO;
        }
        long readTime = System.currentTimeMillis();
        List<Member> members = memberService.query()
                .eq("conversation_id", conversationId)
                .eq("status", 0)
                .ne("user_id", userId).list();
        for (Member m : members) {

            ObjectNode notice = mapper.createObjectNode()
                    .put("conversationId", conversationId)
                    .put("readerId", userId)
                    .put("readSeq", newRead)
                    .put("readTime", readTime);
            pusher.pushToUser(m.getUserId(), new WsFrame(WsType.READ_NOTICE.name(), notice));
        }
        readVO.setReadSeq(newRead);
        readVO.setConversationId(conversationId);
        readVO.setUnreadCount(maxSeq - newRead);


        return readVO;
    }

    @Override
    public void handleReadReport(Long userId, ReadReportDTO dto) {
        if (dto.getConversationId() == null || dto.getReadSeq() == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "conversationId/readSeq is null");
        }
        read(userId, dto.getConversationId(), dto.getReadSeq());
    }

    @Override
    public ReCallMessageVO recall(Long MessageId) {
        Long userId = UserContext.getId();
        if (userId == null || MessageId == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
        Message message = getById(MessageId);
        if (message == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
        if (message.getStatus() != MsgStatus.NORMAL.getCode()) {
            throw new BizException(ErrorCode.MESSAGE_ALREADY_RECALLED.getCode(), ErrorCode.MESSAGE_ALREADY_RECALLED.getMessage());
        }
        if (!userId.equals(message.getSenderId())) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), "不能撤回别人的消息");
        }

        long ageMs = TimeUtils.toMillis(LocalDateTime.now()) - TimeUtils.toMillis(message.getCreateTime());
        if (ageMs > RECALL_WINDOW_WS) {
            throw new BizException(ErrorCode.RECALL_TIME_LIMIT_EXCEEDED.getCode(), ErrorCode.RECALL_TIME_LIMIT_EXCEEDED.getMessage());
        }

        boolean ok = update(
                Wrappers.<Message>update()
                        .eq("sender_id", userId)
                        .eq("id", MessageId)
                        .eq("status", 0)
                        .set("status", 1)
        );
        if (!ok) {
            throw new BizException(ErrorCode.MESSAGE_ALREADY_RECALLED.getCode(), ErrorCode.MESSAGE_ALREADY_RECALLED.getMessage());
        }
        long now = System.currentTimeMillis();
        long conversationId = message.getConversationId();
        List<Member> members = memberService.query().eq("conversation_id", message.getConversationId())
                .eq("status", 0).list();

        for (Member m : members) {
            ObjectNode data = mapper.createObjectNode()
                    .put("conversationId", conversationId)
                    .put("messageId", MessageId)
                    .put("seq", message.getSeq())
                    .put("operatorId", userId)
                    .put("recallTime", now);
            pusher.pushToUser(m.getUserId(), new WsFrame(WsType.MSG_RECALL.name(), data));
        }
        ReCallMessageVO vo = new ReCallMessageVO();
        vo.setMessageId(MessageId);
        vo.setConversationId(message.getConversationId());
        vo.setStatus(MsgStatus.RECALLED.getCode());
        return vo;

    }

    @Override
    public EditMessageVO edit(long messageId, EditMessageDTO dto) {
        if (dto == null || dto.getContent() == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
        if (dto.getContent().length() > MAX_LENGTH) {
            throw new BizException(ErrorCode.MESSAGE_CONTENT_TOO_LONG.getCode(), ErrorCode.MESSAGE_CONTENT_TOO_LONG.getMessage());
        }
        Long userId = UserContext.getId();
        Message message = query().eq("id", messageId).eq("sender_id", userId).one();
        if (message == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_FOUND.getMessage());
        }
        Member member = memberService.query().eq("conversation_id", message.getConversationId())
                .eq("user_id", userId).eq("status", 0).one();
        if (member == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), ErrorCode.UNAUTHORIZED.getMessage());
        }
        LocalDateTime now = LocalDateTime.now();
        update(
                Wrappers.<Message>update()
                        .eq("id", messageId)
                        .eq("sender_id", userId)
                        .eq("status", 0)
                        .set("content", dto.getContent())
                        .set("extra", "编辑")
                        .set("create_time", now)
        );
        List<Member> members = memberService.query()
                .eq("conversation_id", message.getConversationId()).list();
        ObjectNode data = mapper.createObjectNode();
        data.put("conversationId", message.getConversationId())
                .put("messageId", messageId)
                .put("content", dto.getContent())
                .put("editTime", TimeUtils.toMillis(now));
        WsFrame wf = new WsFrame(WsType.MSG_EDIT.name(), data);
        for (Member m : members) {
            pusher.pushToUser(m.getUserId(), wf);
        }
        EditMessageVO vo = new EditMessageVO();
        vo.setEdited(true);
        vo.setContent(dto.getContent());
        vo.setMessageId(messageId);
        vo.setStatus(0);
        return vo;
    }

    @Override
    @Transactional
    public void handleSend(WebSocketSession session, Long senderId, MsgSendDTO dto) {
        if (dto.getClientMsgId() == null || dto.getClientMsgId().isBlank()
                || dto.getMsgType() == null || dto.getMsgType() != MsgType.TEXT.getCode() || dto.getConversationId() == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
        if (dto.getContent() == null || dto.getContent().isBlank())
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "内容不能为空");
        if (dto.getContent().length() > MAX_LENGTH)
            throw new BizException(ErrorCode.MESSAGE_CONTENT_TOO_LONG.getCode(), "内容过长");
        Conversation conversation = conversationMapper.selectById(dto.getConversationId());
        if (conversation == null) throw new BizException(ErrorCode.NOT_FOUND.getCode(), "会话未发现");
        Member self = memberOf(dto.getConversationId(), senderId);
        if (self == null)
            throw new BizException(ErrorCode.NOT_CONVERSATION_MEMBER.getCode(), ErrorCode.NOT_CONVERSATION_MEMBER.getMessage());
        long conversationId = dto.getConversationId();
        Message message = getByClientMsgId(conversationId, dto.getClientMsgId());
        if (message == null) {
            long seq = stringRedisTemplate.opsForValue().increment(SEQ_KEY + conversationId);
            message = new Message();
            message.setConversationId(conversationId);
            message.setContent(dto.getContent());
            message.setClientMsgId(dto.getClientMsgId());
            message.setMsgType(dto.getMsgType());
            message.setSenderId(senderId);
            message.setSeq(seq);
            message.setStatus(MsgStatus.NORMAL.getCode());
            message.setCreateTime(LocalDateTime.now());
            try {
                save(message);
            } catch (DuplicateKeyException e) {
                message = getByClientMsgId(conversationId, dto.getClientMsgId());
                if (message == null) {
                    throw new BizException(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), ErrorCode.INTERNAL_SERVER_ERROR.getMessage());
                }
            }
        }
        if (!senderId.equals(message.getSenderId())) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "消息标识已被使用");
        }
        ackAndPush(session, message);
    }

    private void ackAndPush(WebSocketSession session, Message message) {
        String content = message.getContent();
        String summary = content.length() > SUMMARY_MAX ? content.substring(0, SUMMARY_MAX) + "..." : content;
        long conversationId = message.getConversationId();
        long senderId = message.getSenderId();
        conversationMapper.update(
                Wrappers.<Conversation>update()
                        .eq("id", conversationId)
                        .lt("last_msg_seq", message.getSeq())
                        .set("last_msg_seq", message.getSeq())
                        .set("last_msg_id", message.getId())
                        .set("last_msg_time", message.getCreateTime())
                        .set("last_msg_summary", summary)

        );
        memberService.update(
                Wrappers.<Member>update()
                        .eq("user_id", senderId)
                        .eq("conversation_id", conversationId)
                        .lt("sync_seq", message.getSeq())
                        .set("sync_seq", message.getSeq())
                        .set("read_seq", message.getSeq())
        );
        ObjectNode ack = mapper.createObjectNode()
                .put("clientMsgId", message.getClientMsgId())
                .put("messageId", message.getId())
                .put("conversationId", conversationId)
                .put("seq", message.getSeq())
                .put("sendTime", TimeUtils.toMillis(message.getCreateTime()));
        ObjectNode push = mapper.createObjectNode()
                .put("messageId", message.getId())
                .put("conversationId", conversationId)
                .put("seq", message.getSeq())
                .put("senderId", senderId)
                .put("senderNickname", nicknameOf(senderId))
                .put("msgType", message.getMsgType())
                .put("content", message.getContent())
                .put("status", message.getStatus())
                .put("sendTime", TimeUtils.toMillis(message.getCreateTime()));
        WsFrame ackFrame = new WsFrame(WsType.MSG_ACK.name(), ack);
        WsFrame pushFrame = new WsFrame(WsType.MSG_PUSH.name(), push);
        List<Member> members = memberService.query().eq("conversation_id", conversationId).eq("status", 0).list();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                pusher.pushToSession(session, ackFrame);
                for (Member member : members) {
                    retryQueue.track(member.getUserId(), conversationId, message.getSeq(), pushFrame);
                    pusher.pushToUser(member.getUserId(), pushFrame);
                }
            }
        });
    }

    @Override
    public void handleRecAck(Long userId, RecvAckDTO dto) {
        if (dto.getConversationId() == null || dto.getSeq() == null) {
            return;
        }
        retryQueue.ack(userId, dto.getConversationId(), dto.getSeq());
        memberService.update(
                Wrappers.<Member>update()
                        .eq("user_id", userId)
                        .eq("conversation_id", dto.getConversationId())
                        .lt("sync_seq", dto.getSeq())
                        .set("sync_seq", dto.getSeq())
        );
    }

    @Override
    public List<SessionVO> sessionOf(Long userId) {
        List<Member> members = memberService.query().eq("user_id", userId).eq("status", 0).list();
        if (members.isEmpty()) {
            return List.of();
        }
        List<Long> ids = members.stream().map(m -> m.getConversationId()).toList();
        List<SessionVO> result = new ArrayList<>();
        for (Conversation c : conversationMapper.selectByIds(ids)) {
            SessionVO s = new SessionVO();
            s.setConversationId(c.getId());
            s.setMaxSeq(c.getLastMsgSeq());
            result.add(s);
        }
        return result;
    }

    private String nicknameOf(Long senderId) {

        User user = userService.getById(senderId);
        return user.getNickname() == null ? user.getUsername() : user.getNickname();
    }

    private Member memberOf(long conversationId, Long userId) {
        return memberService.query()
                .eq("conversation_id", conversationId)
                .eq("user_id", userId)
                .eq("status", 0).one();
    }

    private Message getByClientMsgId(long conversationId, String clientMsgId) {
        return query().eq("conversation_id", conversationId)
                .eq("client_msg_id", clientMsgId).one();
    }
}
