package com.yes.imservice.service.impl;

import com.yes.imservice.mapper.ConversationMapper;
import com.yes.imservice.proj.entity.Conversation;
import com.yes.imservice.proj.vo.ConversationVO;
import com.yes.imservice.service.ConversationsService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;

@Service
public class ConversationsServiceImpl extends ServiceImpl<ConversationMapper,Conversation> implements ConversationsService {

    @Override
    public ConversationVO add(long peerUserId) {
        Conversation conversation = new Conversation();
        conversation.setType(0);
        conversation.setCreateTime(LocalDateTime.now());
        save(conversation);
        return null;
    }
}
