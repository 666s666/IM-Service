package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_conversation_member")
public class Member {
    private Long id;
    private Long conversationId;
    private Long userId;
    private Long syncSeq;
    private Long readSeq;

    private Integer pinned;
    private int status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
