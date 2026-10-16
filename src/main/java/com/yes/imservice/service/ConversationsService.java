package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.entity.Conversation;
import com.yes.imservice.proj.vo.ConversationVO;

public interface ConversationsService extends IService<Conversation> {
    ConversationVO add(long peerUserId);
}
