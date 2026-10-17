package com.yes.imservice.proj.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,32}$",message="用户名长度需要4~32")
    private String username;
    @NotBlank
    @Size(min=6,max=32,message="密码长度必须在6~32")
    private String password;
    @Size(max=32)
    private String nickname;
}
