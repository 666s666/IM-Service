package com.yes.imservice.controller;

import com.yes.imservice.context.UserContext;
import com.yes.imservice.proj.dto.PinnedDTO;
import com.yes.imservice.proj.dto.ReadDTO;
import com.yes.imservice.proj.dto.SaveDraftDTO;
import com.yes.imservice.proj.dto.SingleConvDTO;
import com.yes.imservice.proj.result.PageResult;
import com.yes.imservice.proj.result.Result;
import com.yes.imservice.proj.vo.*;
import com.yes.imservice.service.ConversationsService;
import com.yes.imservice.service.DraftService;
import com.yes.imservice.service.MessageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/conversations")
@Tag(name = "会话接口")
public class ConversationsController {
    @Autowired
    ConversationsService conversationsService;
    @Autowired
    MessageService messageService;
    @Autowired
    DraftService draftService;

    @PostMapping("/single")
    public Result<ConversationVO> create(@RequestBody SingleConvDTO singleConvDTO) {
        return Result.success(conversationsService.add(singleConvDTO.getPeerUserId()));
    }

    @GetMapping
    public Result<PageResult<ConversationListVO>> list(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(conversationsService.page(page, pageSize));

    }

    @PostMapping("/{conversationId}/draft")
    public Result<DraftVO> saveDraft(@PathVariable long conversationId, @RequestBody SaveDraftDTO dto) {
        return Result.success(draftService.saveDraft(conversationId, dto, UserContext.getId()));
    }

    @GetMapping("/{conversationId}/draft")
    public Result<DraftVO> getDraft(@PathVariable long conversationId) {
        return Result.success(draftService.getDraft(conversationId));
    }

    @PostMapping("/read-all")
    public Result readAll() {
        conversationsService.readAll();
        return Result.success();
    }

    @GetMapping("/{conversationId}/messages")
    public Result<MessagePageVO> messagePull(@PathVariable Long conversationId, @RequestParam(value = "cursor", required = false) Long cursor, @RequestParam(value = "direction", defaultValue = "forward") String direction, @RequestParam(value = "limit", defaultValue = "50") Integer limit) {
        return Result.success(messageService.pull(UserContext.getId(), conversationId, cursor, direction, limit));
    }

    @PutMapping("/{conversationId}/read")
    public Result<ReadVO> read(@PathVariable Long conversationId, @RequestBody ReadDTO readDTO) {
        return Result.success(messageService.read(UserContext.getId(), conversationId, readDTO.getReadSeq()));
    }

    @PutMapping("/{conversationId}/pinned")
    public Result<PinnedVO> pinned(@PathVariable Long conversationId, @RequestBody PinnedDTO pinnedDTO) {
        return Result.success(conversationsService.pinned(conversationId, pinnedDTO.getPinned()));
    }
}
