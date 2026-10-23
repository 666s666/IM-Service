package com.yes.imservice.controller;

import com.yes.imservice.proj.dto.CreateGroupDTO;
import com.yes.imservice.proj.result.Result;
import com.yes.imservice.proj.vo.CreateGroupVO;
import com.yes.imservice.service.GroupService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@Tag(name = "群聊接口")
@RequestMapping("/groups")
public class GroupController {
    @Autowired
    GroupService groupService;

    @PostMapping
    public Result<CreateGroupVO> create(@RequestBody CreateGroupDTO dto) {
        return Result.success(groupService.create(dto));
    }
}
