package com.yes.imservice.enums;

import lombok.Getter;

@Getter
public enum ConversationType {
    SINGLE(1,"单聊"),
    GROUP(2,"群聊");
    private final int code ;
    private final String msg;
    ConversationType(int code, String msg){
        this.code = code;
        this.msg = msg;
    }
}
