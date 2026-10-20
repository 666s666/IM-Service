package com.yes.imservice.proj.dto;

import lombok.Data;

@Data
public class RecvAckDTO {
    private Long conversationId;
    private Long messageId;
    private Long seq;
}
