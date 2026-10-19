package com.yes.imservice.proj.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationRow {
    private Long conversationId;
    private Integer type;
    private String convKey;
    private Long lastMsgId;
    private Long lastMsgSeq;
    private String lastMsgSummary;
    private LocalDateTime lastMsgTime;
    private Integer pinned;
    private Long unreadCount;


}
