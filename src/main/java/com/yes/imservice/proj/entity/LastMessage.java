package com.yes.imservice.proj.entity;

import lombok.Data;

@Data
public class LastMessage {
    private long messageId;
    private long seq;
    private long senderId;
    private int msgType;
    private String summary;
    private long sendTime;
}
