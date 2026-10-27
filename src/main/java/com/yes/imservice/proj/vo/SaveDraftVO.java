package com.yes.imservice.proj.vo;

import lombok.Data;

@Data
public class SaveDraftVO {
    private long conversationId;
    private String content;
    private long updatedAt;
}
