package com.yes.imservice.controller;

import com.yes.imservice.proj.result.Result;
import com.yes.imservice.proj.vo.ConversationVO;
import com.yes.imservice.service.ConversationsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/conversations")
@Tag(name="会话接口")
public class ConversationsController {
    @Autowired
    ConversationsService conversationsService;
    @PostMapping("/single")
    public Result<ConversationVO> create(@RequestBody Long peerUserId){
            return Result.success(conversationsService.add(peerUserId));
    }
}
