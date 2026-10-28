package com.yes.imservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.enums.WsType;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.mapper.DraftMapper;
import com.yes.imservice.proj.dto.SaveDraftDTO;
import com.yes.imservice.proj.entity.Conversation;
import com.yes.imservice.proj.entity.Draft;
import com.yes.imservice.proj.entity.Member;
import com.yes.imservice.proj.entity.WsFrame;
import com.yes.imservice.proj.vo.DraftVO;
import com.yes.imservice.service.ConversationsService;
import com.yes.imservice.service.DraftService;
import com.yes.imservice.service.MemberService;
import com.yes.imservice.utils.TimeUtils;
import com.yes.imservice.websocket.LocalMessagePusher;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;

@Service
public class DraftServiceImpl extends ServiceImpl<DraftMapper, Draft> implements DraftService {
    private final int MAX_DRAFT_LENGTH = 4096;
    @Autowired
    LocalMessagePusher pusher;
    @Autowired
    ObjectMapper mapper;
    @Autowired
    ConversationsService conversationService;
    @Autowired
    MemberService memberService;

    @Override
    public DraftVO saveDraft(long conversationId, SaveDraftDTO dto, Long userId) {
        String content = dto == null ? "" : dto.getContent();
        if (content == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "content not is null");
        }
        DraftVO vo = insert(userId, conversationId, content);
        broadcast(userId, vo);
        return vo;

    }

    DraftVO insert(Long userId, long conversationId, String content) {
        check(userId, conversationId);
        if (content.length() > MAX_DRAFT_LENGTH) {
            throw new BizException(ErrorCode.MESSAGE_CONTENT_TOO_LONG.getCode(), "草稿内容超限（最多 4096 字符）");
        }
        LocalDateTime now = LocalDateTime.now();

        Draft draft = query().eq("user_id", userId)
                .eq("conversation_id", conversationId).one();

        if (draft == null) {
            Draft insert = new Draft();
            insert.setConversationId(conversationId);
            insert.setUserId(userId);
            insert.setContent(content);
            insert.setCreateTime(now);
            insert.setUpdateTime(now);
            try {
                save(insert);
            } catch (DuplicateKeyException e) {

                draft = query().eq("user_id", userId)
                        .eq("conversation_id", conversationId).one();
                if (draft == null) throw e;
            }
        }
        if (draft != null) {
            draft.setContent(content);
            draft.setUpdateTime(now);
            updateById(draft);
        }

        DraftVO vo = new DraftVO();
        vo.setConversationId(conversationId);
        vo.setContent(content);
        vo.setUpdatedAt(TimeUtils.toMillis(now));
        return vo;
    }

    private void broadcast(long conversationId, DraftVO vo) {
        ObjectNode data = mapper.createObjectNode()
                .put("conversationId", conversationId)
                .put("content", vo.getContent())
                .put("updatedAt", vo.getUpdatedAt());

        pusher.pushToUser(UserContext.getId(), new WsFrame(WsType.DRAFT_SYNC.name(), data));
    }

    @Override
    public DraftVO getDraft(long conversationId) {
        check(conversationId, UserContext.getId());
        Draft draft = query().eq("conversation_id", conversationId)
                .eq("user_id", UserContext.getId()).one();
        DraftVO vo = new DraftVO();
        if (draft == null) {
            vo.setContent("");
            vo.setUpdatedAt(0);
            vo.setConversationId(conversationId);
            return vo;
        }
        BeanUtils.copyProperties(draft, vo);
        vo.setUpdatedAt(TimeUtils.toMillis(draft.getUpdateTime()));

        return vo;
    }

    @Override
    public void handleDraftSync(Long userId, DraftVO dto) {
        if (dto == null) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), ErrorCode.BAD_REQUEST.getMessage());
        }
        String content = dto.getContent() == null ? "" : dto.getContent();
        DraftVO vo = insert(userId, dto.getConversationId(), content);
        broadcast(dto.getConversationId(), vo);

    }

    private void check(long conversationId, Long userId) {
        Conversation conversation = conversationService.getById(conversationId);
        if (conversation == null) {
            throw new BizException(ErrorCode.NOT_CONVERSATION_MEMBER.getCode(), ErrorCode.NOT_CONVERSATION_MEMBER.getMessage());
        }

        Member member = memberService.query().eq("conversation_id", conversationId)
                .eq("user_id", userId).eq("status", 0).one();
        if (member == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), ErrorCode.UNAUTHORIZED.getMessage());
        }
    }
}
