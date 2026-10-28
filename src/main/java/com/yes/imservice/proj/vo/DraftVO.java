package com.yes.imservice.proj.vo;

import lombok.Data;

@Data
public class DraftVO {
    private long conversationId;
    private String content;
    private long updatedAt;
}
