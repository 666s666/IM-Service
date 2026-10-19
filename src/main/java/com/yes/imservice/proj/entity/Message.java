package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("t_message")
@Data
public class Message {
    private Long id;
    private Long conversationId;
    private Long seq;
    private Long senderId;
    private Integer msgType;
    private String content;
    private String clientMsgId;
    private Integer status;
    private String extra;
    private LocalDateTime createTime;
}
