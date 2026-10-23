package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("t_group")
@Data
public class Group {
    private long id;
    private long conversationId;
    private String name;
    private long ownerId;
    private String avatar;
    private int maxMember;
    private LocalDateTime createTime;
}
