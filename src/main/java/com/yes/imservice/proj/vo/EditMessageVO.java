package com.yes.imservice.proj.vo;

import lombok.Data;

@Data
public class EditMessageVO {
    private long messageId;
    private long conversationId;
    private String content;
    private int status;
    private boolean edited;
}
