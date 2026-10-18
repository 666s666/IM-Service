package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ConversationType;
import com.yes.imservice.mapper.ConversationMapper;
import com.yes.imservice.proj.entity.*;
import com.yes.imservice.proj.result.PageResult;
import com.yes.imservice.proj.vo.ConversationListVO;
import com.yes.imservice.proj.vo.ConversationVO;
import com.yes.imservice.service.ConversationsService;
import com.yes.imservice.service.MemberService;
import com.yes.imservice.service.MessageService;
import com.yes.imservice.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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
    String KEY = "user:";

    @Override
    public ConversationVO add(long peerUserId) {
//        Object json = stringRedisTemplate.opsForValue().get(KEY + peerUserId);

        Conversation conversation = new Conversation();
        conversation.setType(ConversationType.SINGLE.getCode());
        conversation.setCreateTime(LocalDateTime.now());
        save(conversation);
        ConversationVO cv = new ConversationVO();
        cv.setConversationId(conversation.getId());
        cv.setType(ConversationType.SINGLE.getCode());
        cv.setCreateTime(conversation.getCreateTime());
        Peer peer = new Peer();
        UserInfo user = userService.getByUserId(peerUserId);
        BeanUtils.copyProperties(user, peer);
        cv.setPeer(peer);
        return cv;
    }

    @Override
    @Transactional
    public PageResult<ConversationListVO> page(int page, int pageSize) {
        Long userId = UserContext.getId();
        Page<Conversation> pages = query().eq("user_id", userId).orderByDesc("create_time").page(new Page<>(page, pageSize));
        List<Conversation> conversations = pages.getRecords();

        List<ConversationListVO> list = conversations.stream().map(c -> {
            Message message = messageService.query().eq("id", c.getLastMsgId()).eq("conversation_id", c.getId()).one();
            Member member = memberService.query().eq("conversation_id", c.getId()).one();
            User peerId = userService.getById(member.getId());
            Peer peer = new Peer();
            BeanUtils.copyProperties(peerId, peer);
            peer.setUserId(peerId.getId());
            ConversationListVO v = new ConversationListVO();
            LastMessage lastMessage = new LastMessage();
            lastMessage.setMessageId(c.getLastMsgId());
            lastMessage.setSeq(c.getLastMsgSeq());
            lastMessage.setSummary(c.getLastMsgSummary());
            lastMessage.setMsgType(message.getMsgType());
            lastMessage.setSendTime(c.getLastMsgTime().getLong(null));
            lastMessage.setSenderId(message.getSenderId());
            v.setConversationId(c.getId());
            v.setType(c.getType());
            v.setPinned(member.getPinned());
            v.setPeer(peer);
            v.setLastMessage(lastMessage);
            v.setUnreadCount(member.getUnreadCount());
            v.setLastMsgTime(c.getLastMsgTime());
            return v;

        }).toList();
        return new PageResult(pages.getTotal(), list);
    }
}
