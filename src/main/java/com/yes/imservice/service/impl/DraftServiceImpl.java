package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.DraftMapper;
import com.yes.imservice.proj.dto.SaveDraftDTO;
import com.yes.imservice.proj.entity.Draft;
import com.yes.imservice.proj.vo.SaveDraftVO;
import com.yes.imservice.service.DraftService;
import com.yes.imservice.utils.TimeUtils;
import org.springframework.stereotype.Service;

@Service
public class DraftServiceImpl extends ServiceImpl<DraftMapper, Draft> implements DraftService {
    private final int MAX_DRAFT_LENGTH = 4096;

    @Override
    public SaveDraftVO saveDraft(long conversationId, SaveDraftDTO dto) {
        if (dto.getContent().length() > MAX_DRAFT_LENGTH) {
            throw new BizException(ErrorCode.MESSAGE_CONTENT_TOO_LONG.getCode(), ErrorCode.MESSAGE_CONTENT_TOO_LONG.getMessage());
        }
        Draft draft = query().eq("user_id", UserContext.getId())
                .eq("conversation_id", conversationId).one();
        if (draft == null) {
            draft = new Draft();
            draft.setCreateTime(TimeUtils.toDate(dto.getUpdateAt()));
            draft.setUserid(UserContext.getId());
        }
        draft.setContent(dto.getContent());
        draft.setUpdateTime(TimeUtils.toDate(dto.getUpdateAt()));
        SaveDraftVO vo = new SaveDraftVO();
        vo.setContent(dto.getContent());
        vo.setUpdatedAt(dto.getUpdateAt());
        vo.setConversationId(conversationId);
        return vo;

    }
}
