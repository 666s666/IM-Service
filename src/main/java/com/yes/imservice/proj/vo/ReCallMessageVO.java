package com.yes.imservice.proj.vo;

import lombok.Data;

@Data
public class ReCallMessageVO {
    private long messageId;
    private long conversationId;
    private int status;
}
