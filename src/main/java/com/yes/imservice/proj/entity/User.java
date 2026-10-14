package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_user")
public class User {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String password;
    private int status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
