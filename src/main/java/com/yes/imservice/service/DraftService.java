package com.yes.imservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yes.imservice.proj.dto.SaveDraftDTO;
import com.yes.imservice.proj.entity.Draft;
import com.yes.imservice.proj.vo.SaveDraftVO;

public interface DraftService extends IService<Draft> {
    SaveDraftVO saveDraft(long conversationId, SaveDraftDTO dto);
}
