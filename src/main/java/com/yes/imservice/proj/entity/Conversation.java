package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_conversation")
public class Conversation {
    private long id;
    private int type;
    private String convKey;
    private String lastMsgId;
    private String lastMsgSeq;
    private String lastMsgSummary;
    private String lastMsgTime;
    private LocalDateTime createTime;
}
