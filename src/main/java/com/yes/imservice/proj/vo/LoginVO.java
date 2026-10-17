package com.yes.imservice.proj.vo;

import com.yes.imservice.proj.entity.UserInfo;
import lombok.Data;

@Data
public class LoginVO {
    private String accessToken;
    private Long expiresIn;
    private UserInfo userInfo;
}
