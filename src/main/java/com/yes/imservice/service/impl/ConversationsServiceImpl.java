package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ConversationType;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.enums.WsType;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.ConversationMapper;
import com.yes.imservice.mapper.UserMapper;
import com.yes.imservice.proj.entity.*;
import com.yes.imservice.proj.result.PageResult;
import com.yes.imservice.proj.vo.ConversationListVO;
import com.yes.imservice.proj.vo.ConversationVO;
import com.yes.imservice.proj.vo.PinnedVO;
import com.yes.imservice.proj.vo.ReadVO;
import com.yes.imservice.service.ConversationsService;
import com.yes.imservice.service.MemberService;
import com.yes.imservice.service.MessageService;
import com.yes.imservice.service.UserService;
import com.yes.imservice.utils.TimeUtils;
import com.yes.imservice.websocket.MessagePusher;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ConversationsServiceImpl extends ServiceImpl<ConversationMapper, Conversation> implements ConversationsService {
    @Autowired
    UserService userService;
    @Autowired
    MemberService memberService;
    @Autowired
    MessageService messageService;
    @Autowired
    StringRedisTemplate stringRedisTemplate;
    @Autowired
    ConversationMapper conversationMapper;
    String KEY = "user:";
    @Autowired
    MessagePusher pusher;
    @Autowired
    ObjectMapper mapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public ConversationVO add(Long peerUserId) {
//        Object json = stringRedisTemplate.opsForValue().get(KEY + peerUserId);
        long userId = UserContext.getId();
        if (peerUserId == null) throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "peerUserId is null");
        if (peerUserId == userId) throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "peerId==userId");
        UserInfo userInfo = userService.getByUserId(peerUserId);
        String convKey = "single:" + Math.min(userId, peerUserId) + ":" + Math.max(userId, peerUserId);
        Conversation conversation = query().eq("conv_key", convKey).one();
        if (conversation == null) {
            conversation = new Conversation();
            conversation.setType(ConversationType.SINGLE.getCode());
            conversation.setCreateTime(LocalDateTime.now());
            conversation.setLastMsgSeq(0L);
            conversation.setConvKey(convKey);
            try {
                save(conversation);
            } catch (DuplicateKeyException e) {
                conversation = query().eq("conv_key", convKey).one();
            }
            if (conversation == null) {
                throw new BizException(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "并发创建会话错误");
            }

        }
        ensureMember(conversation.getId(), userId);
        ensureMember(conversation.getId(), peerUserId);
        ConversationVO cv = new ConversationVO();
        cv.setConversationId(conversation.getId());
        cv.setType(ConversationType.SINGLE.getCode());
        cv.setCreateTime(TimeUtils.toMillis(conversation.getCreateTime()));
        Peer peer = new Peer();

        BeanUtils.copyProperties(userInfo, peer);
        peer.setUserId(peerUserId);
        cv.setPeer(peer);
        return cv;
    }

    private void ensureMember(long conversationId, long userId) {
        boolean exist = memberService.query().eq("conversation_id", conversationId)
                .eq("user_id", userId).count() > 0;
        if (exist) return;
        Member m = new Member();
        m.setConversationId(conversationId);
        m.setUserId(userId);
        m.setSyncSeq(0L);
        m.setReadSeq(0L);
        m.setPinned(0);
        m.setStatus(0);
        try {
            memberService.save(m);
        } catch (DuplicateKeyException ignored) {
        }
    }

    @Override
    @Transactional
    public PageResult<ConversationListVO> page(int page, int pageSize) {
        Long userId = UserContext.getId();
        IPage<ConversationRow> p = conversationMapper.selectConversationPage(new Page<ConversationRow>(page, pageSize), userId);
        List<ConversationRow> rows = p.getRecords();
        if (rows.isEmpty()) {
            return new PageResult<>(p.getTotal(), List.of());
        }
        List<Long> msgId = rows.stream().map(ConversationRow::getLastMsgId).filter(Objects::nonNull).toList();
        Map<Long, Message> msgMap = msgId.isEmpty() ? Map.of() : messageService.listByIds(msgId).stream().collect(Collectors.toMap(Message::getId, m -> m));
        List<Long> peerIds = rows.stream().filter(r -> r != null && r.getType() == ConversationType.SINGLE.getCode())
                .map(r -> peerIdOf(r.getConvKey(), userId))
                .filter(Objects::nonNull).toList();
        Map<Long, User> userMap = peerIds.isEmpty() ? Map.of() : userService.listByIds(peerIds).stream().collect(Collectors.toMap(User::getId, u -> u));
        List<ConversationListVO> list = rows.stream().map(r -> {
            ConversationListVO vo = new ConversationListVO();
            vo.setConversationId(r.getConversationId());
            vo.setType(r.getType());
            vo.setPinned(r.getPinned() == null ? 0 : r.getPinned());
            vo.setUnreadCount(r.getUnreadCount() == null ? 0L : r.getUnreadCount());
            vo.setLastMsgTime(TimeUtils.toMillis(r.getLastMsgTime()));
            if (r.getType() != null && r.getType() == ConversationType.SINGLE.getCode()) {
                Long peerId = peerIdOf(r.getConvKey(), userId);
                User user = peerId == null ? null : userMap.get(peerId);
                if (user != null) {
                    Peer peer = new Peer();
                    peer.setAvatar(user.getAvatar());
                    peer.setNickname(user.getNickname());
                    peer.setUserId(peerId);
                    vo.setPeer(peer);
                }
            }
            if (r.getLastMsgId() != null) {
                Message message = msgMap.get(r.getLastMsgId());
                if (message != null) {
                    LastMessage lastMessage = new LastMessage();
                    lastMessage.setSummary(r.getLastMsgSummary());
                    lastMessage.setSeq(r.getLastMsgSeq());
                    lastMessage.setMessageId(message.getId());
                    lastMessage.setMsgType(message.getMsgType());
                    lastMessage.setSendTime(TimeUtils.toMillis(message.getCreateTime()));
                    lastMessage.setSenderId(message.getSenderId());
                    vo.setLastMessage(lastMessage);
                }


            }
            return vo;
        }).toList();
        return new PageResult<>(p.getTotal(), list);
    }

    private Long peerIdOf(String convKey, Long userId) {
        if (convKey == null || !convKey.startsWith("single:")) {
            return null;
        }

        String[] s = convKey.split(":");
        if (s.length != 3) return null;
        long a = Long.parseLong(s[1]);
        long b = Long.parseLong(s[2]);
        return userId == a ? b : a;

    }

    @Override
    @Transactional
    public void readAll() {
        Long userId = UserContext.getId();
        List<Member> list = memberService.query().eq("user_id", userId).list();
        List<Long> ids = list.stream().map(Member::getConversationId).toList();
        Map<Long, Conversation> conversations = listByIds(ids).stream().filter(Objects::nonNull).collect(Collectors.toMap(Conversation::getId, m -> m));

        list.forEach(m -> {
            Conversation c = conversations.get(m.getConversationId());
            Long maxSeq = c.getLastMsgSeq();
            memberService.update(
                    Wrappers.<Member>lambdaUpdate()
                            .eq(Member::getUserId, userId)
                            .eq(Member::getConversationId, c.getId())
                            .set(Member::getReadSeq, maxSeq)
            );
        });


    }

    @Override
    public ReadVO read(Long conversationId, Long readSeq) {
        if (readSeq == null) throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "readSeq not can null");
        Long userId = UserContext.getId();
        Member user = memberService.query().eq("user_id", userId).eq("conversation_id", conversationId).one();
        Conversation conversation = getById(conversationId);
        if (conversation == null)
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), ErrorCode.NOT_FOUND.getMessage());
        if (user == null) throw new BizException(ErrorCode.FORBIDDEN.getCode(), ErrorCode.FORBIDDEN.getMessage());
        long maxSeq = conversation.getLastMsgSeq();
        long target = Math.clamp(readSeq, 0, maxSeq);
        long newRead = Math.max(target, user.getReadSeq());
        ReadVO readVO = new ReadVO();
        memberService.update(
                Wrappers.<Member>lambdaUpdate().eq(Member::getUserId, userId)
                        .eq(Member::getConversationId, conversationId)
                        .lt(Member::getReadSeq, newRead)
                        .set(Member::getReadSeq, newRead)

        );
        readVO.setReadSeq(newRead);
        readVO.setConversationId(conversationId);
        readVO.setUnreadCount(maxSeq - newRead);
        Long peerId = peerIdOf(conversation.getConvKey(), userId);
        if (peerId != null) {
            WsFrame frame = new WsFrame();
            ObjectNode data = mapper.createObjectNode()
                    .put("conversationId", conversationId)
                    .put("readerId", userId)
                    .put("readSeq", newRead)
                    .put("readTime", TimeUtils.toMillis(LocalDateTime.now()));
            frame.setType(WsType.READ_NOTICE.name());
            frame.setData(data);
            pusher.pushToUser(peerId, frame);
        }
        return readVO;
    }

    @Override
    public PinnedVO pinned(Long conversationId, Integer pinned) {
        if (conversationId == null || pinned == null || (pinned != 1 && pinned != 2)) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
        Long userId = UserContext.getId();
        Member user = memberService.query().eq("user_id", userId).eq("conversation_id", conversationId).one();

        if (user == null) {
            throw new BizException(ErrorCode.FORBIDDEN.getCode(), "用户不在会话中");
        }
        Conversation c = getById(conversationId);
        if (c == null) {
            throw new BizException(ErrorCode.NOT_FOUND.getCode(), "会话不存在");
        }
        memberService.update(
                Wrappers.<Member>lambdaUpdate()
                        .eq(Member::getUserId, userId)
                        .eq(Member::getConversationId, conversationId)
                        .set(Member::getPinned, pinned)
        );
        PinnedVO vo = new PinnedVO();
        vo.setPinned(pinned);
        vo.setConversationId(conversationId);
        return vo;
    }


}
