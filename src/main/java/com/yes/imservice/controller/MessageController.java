package com.yes.imservice.controller;

import com.yes.imservice.proj.dto.EditMessageDTO;
import com.yes.imservice.proj.result.Result;
import com.yes.imservice.proj.vo.EditMessageVO;
import com.yes.imservice.proj.vo.ReCallMessageVO;
import com.yes.imservice.service.MessageService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "消息接口")
@Slf4j
@RequestMapping("/messages")
public class MessageController {
    @Autowired
    MessageService messageService;

    @PostMapping("/{messageId}/recall")
    public Result<ReCallMessageVO> retract(@PathVariable Long messageId) {
        return Result.success(messageService.recall(messageId));
    }

    @PutMapping("/{messageId}/edit")
    public Result<EditMessageVO> edit(@PathVariable long messageId, @RequestBody EditMessageDTO editMessageDTO) {
        return Result.success(messageService.edit(messageId, editMessageDTO));
    }
}
