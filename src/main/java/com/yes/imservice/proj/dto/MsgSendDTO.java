package com.yes.imservice.proj.dto;

import lombok.Data;

@Data
public class MsgSendDTO {
    private String clientMsgId;
    private Long ConversationId;
    private Integer msgType;
    private String content;
}
