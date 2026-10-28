package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.dto.SaveDraftDTO;
import com.yes.imservice.proj.entity.Draft;
import com.yes.imservice.proj.vo.DraftVO;

public interface DraftService extends IService<Draft> {
    DraftVO saveDraft(long conversationId, SaveDraftDTO dto, Long userId);

    DraftVO getDraft(long conversationId);

    void handleDraftSync(Long userId, DraftVO dto);
}
