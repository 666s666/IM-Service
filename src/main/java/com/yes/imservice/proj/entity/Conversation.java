package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_conversation")
public class Conversation {
    private Long id;
    private Integer type;
    private String convKey;
    private Long lastMsgId;
    private Long lastMsgSeq;
    private String lastMsgSummary;
    private LocalDateTime lastMsgTime;
    private LocalDateTime createTime;
}
