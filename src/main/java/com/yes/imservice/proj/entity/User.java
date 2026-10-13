package com.yes.imservice.proj.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Integer userId;
    private String userName;
    private String nickName;
    private String avatar;
    private String passWord;
    private int status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
