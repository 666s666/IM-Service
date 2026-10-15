package com.yes.imservice.controller;

import com.yes.imservice.proj.dto.LoginDTO;
import com.yes.imservice.proj.dto.RegisterDTO;
import com.yes.imservice.proj.result.Result;
import com.yes.imservice.proj.vo.RegisterVO;
import com.yes.imservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@Tag(name = "用户接口")
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserService userService;
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<RegisterVO> register(@RequestBody @Valid RegisterDTO registerDTO){
        RegisterVO registerVO = userService.add(registerDTO);
        return Result.success(registerVO);
    }
    @PostMapping("/login")
    @Operation(summary="用户登入")
    public Result login(@RequestBody @Valid LoginDTO loginDTO){
        return Result.success(userService.login(loginDTO));
    }

}
