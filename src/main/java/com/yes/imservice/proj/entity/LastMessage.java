package com.yes.imservice.proj.entity;

import com.yes.imservice.enums.MsgType;
import lombok.Data;

@Data
public class LastMessage {
    private long messageId;
    private long seq;
    private Long senderId;
    private MsgType msgType;
    private String summary;
    private Long sendTime;
}
