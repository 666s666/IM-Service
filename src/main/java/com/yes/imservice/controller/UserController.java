package com.yes.imservice.controller;

import com.yes.imservice.context.UserContext;
import com.yes.imservice.proj.dto.PageDTO;
import com.yes.imservice.proj.entity.UserInfo;
import com.yes.imservice.proj.result.PageResult;
import com.yes.imservice.proj.result.Result;
import com.yes.imservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@Tag(name = "用户接口")
public class UserController {
    @Autowired
    UserService userService;

    @GetMapping("/me")
    @Operation(summary = "用户信息")
    public Result<UserInfo> me() {
        return Result.success(userService.getByUserId(UserContext.getId()));
    }

    @GetMapping
    @Operation(summary = "搜索用户")
    public Result<PageResult> search(@RequestParam(defaultValue = "") String keyword, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(userService.page(new PageDTO(keyword, page, pageSize)));

    }
}
