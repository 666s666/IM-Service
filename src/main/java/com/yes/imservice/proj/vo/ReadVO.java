package com.yes.imservice.proj.vo;

import lombok.Data;

@Data
public class ReadVO {
    private Long conversationId;
    private Long readSeq;
    private Long unreadCount;
}
