package com.yes.imservice.service.impl;

import com.yes.imservice.enums.ConversationType;
import com.yes.imservice.mapper.ConversationMapper;
import com.yes.imservice.proj.entity.Conversation;
import com.yes.imservice.proj.entity.Peer;
import com.yes.imservice.proj.entity.User;
import com.yes.imservice.proj.entity.UserInfo;
import com.yes.imservice.proj.vo.ConversationVO;
import com.yes.imservice.service.ConversationsService;
import com.yes.imservice.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;

@Service
public class ConversationsServiceImpl extends ServiceImpl<ConversationMapper,Conversation> implements ConversationsService {
    @Autowired
    UserService userService;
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
        BeanUtils.copyProperties(user,peer);

        cv.setPeer(peer);
        return cv;
    }
}
