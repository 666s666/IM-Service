package com.yes.imservice.proj.dto;

import lombok.Data;

@Data
public class MsgSendDTO {
    private String clientMsgId;
    private Long conversationId;
    private Integer msgType;
    private String content;
}
