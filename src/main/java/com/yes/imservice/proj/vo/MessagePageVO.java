package com.yes.imservice.proj.vo;

import lombok.Data;

import java.util.List;

@Data
public class MessagePageVO {
    private long conversationId;
    private String direction;
    private List<MessageVO> messages;
    private boolean hasMore;
    private long maxSeq;
}
