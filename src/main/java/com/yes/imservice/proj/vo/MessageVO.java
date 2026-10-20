package com.yes.imservice.proj.vo;

import lombok.Data;

@Data
public class MessageVO {
    private Long messageId;
    private Long sendTime;
    private Long conversationId;
    private Long seq;
    private Long senderId;
    private Integer msgType;
    private String content;

    private Integer status;


}
