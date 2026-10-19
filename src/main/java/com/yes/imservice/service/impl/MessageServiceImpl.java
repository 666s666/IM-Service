package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.MessageMapper;
import com.yes.imservice.proj.entity.Conversation;
import com.yes.imservice.proj.entity.Member;
import com.yes.imservice.proj.entity.Message;
import com.yes.imservice.proj.vo.MessagePageVO;
import com.yes.imservice.proj.vo.MessageVO;
import com.yes.imservice.service.MemberService;
import com.yes.imservice.service.MessageService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Autowired
    ConversationsServiceImpl conversationService;
    @Autowired
    MemberService memberService;

    @Override
    public MessagePageVO pull(Long conversationId, Long cursor, String direction, Integer limit) {
        Conversation conversation = conversationService.getById(conversationId);
        if (conversation == null) throw new BizException(ErrorCode.NOT_FOUND.getCode(), "会话未发现");
        Long userId = UserContext.getId();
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
        int size = Math.min(Math.max(limit, 0), 100);
        long maxSeq = conversation.getLastMsgSeq() == null ? 0 : conversation.getLastMsgSeq();
        long c = cursor != 0 ? cursor : (forward ? 0L : maxSeq);
        List<Message> rows = forward ? query().eq("conversation_id", conversationId)
                .orderByAsc("seq").last("limit" + (size + 1)).list()
                : query().eq("conversation_id", conversationId).orderByDesc("seq").last("limit" + (size + 1)).list();
        boolean hasMore = rows.size() > size;
        List<Message> pageRows = hasMore ? rows.subList(0, size) : rows;
        List<MessageVO> messageVO = pageRows.stream().map(r -> {
            MessageVO ms = new MessageVO();
            BeanUtils.copyProperties(r, ms);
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
