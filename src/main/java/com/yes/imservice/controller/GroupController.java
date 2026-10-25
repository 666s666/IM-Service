package com.yes.imservice.controller;

import com.yes.imservice.proj.dto.CreateGroupDTO;
import com.yes.imservice.proj.result.Result;
import com.yes.imservice.proj.vo.CreateGroupVO;
import com.yes.imservice.proj.vo.MembersVO;
import com.yes.imservice.service.GroupService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PostMapping("/{groupId}/members")
    public Result invite(@PathVariable long groupId, @RequestBody List<Long> userIds) {
        groupService.invite(groupId, userIds);
        return Result.success();
    }

    @GetMapping("/{groupId}/members")
    public Result<MembersVO> list(@PathVariable long groupId) {
        return Result.success(groupService.list(groupId));
    }

    @DeleteMapping("/{groupId}/members/me")
    public Result secession(@PathVariable long groupId) {
        groupService.secession(groupId);
        return Result.success();
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public Result remove(@PathVariable long groupId, @PathVariable long userId) {
        groupService.delete(userId, groupId);
        return Result.success();
    }
}
