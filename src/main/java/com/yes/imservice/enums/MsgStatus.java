package com.yes.imservice.enums;

import lombok.Getter;

@Getter
public enum MsgStatus {
    NORMAL(0,"正常"),
    RECALLED(1,"已撤回");
    private final int code;
    private final String msg;
    MsgStatus(int code,String msg){
        this.code = code;
        this.msg = msg;
    }
}
