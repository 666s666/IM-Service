package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_conversation_draft")
public class Draft {
    private long id;
    private long conversationId;
    private long userid;
    private String content;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
