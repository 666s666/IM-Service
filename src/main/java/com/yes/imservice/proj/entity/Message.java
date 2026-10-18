package com.yes.imservice.proj.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yes.imservice.enums.MsgStatus;
import com.yes.imservice.enums.MsgType;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("t_message")
@Data
public class Message {
    private Long id;
    private Long conversationId;
    private Long seq;
    private Long senderId;
    private MsgType msgType;
    private String content;
    private String clientMagId;
    private MsgStatus status;
    private String extra;
    private LocalDateTime createTime;
}
