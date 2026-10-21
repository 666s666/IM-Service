package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.entity.Conversation;
import com.yes.imservice.proj.result.PageResult;
import com.yes.imservice.proj.vo.ConversationListVO;
import com.yes.imservice.proj.vo.ConversationVO;
import com.yes.imservice.proj.vo.PinnedVO;

public interface ConversationsService extends IService<Conversation> {
    ConversationVO add(Long peerUserId);

    PageResult<ConversationListVO> page(int page, int pageSize);

    void readAll();


    PinnedVO pinned(Long conversationId, Integer pinned);


}
