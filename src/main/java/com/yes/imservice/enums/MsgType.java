package com.yes.imservice.enums;

import lombok.Getter;

@Getter
public enum MsgType {
    TEXT(1,"文本"),
    IMAGE(2,"图像"),
    AUDIO(3,"音频"),
    VIDEO(4,"视频"),
    SYSTEM(5,"系统消息");
    private final int code;
    private final String msg;
    MsgType(int code, String msg){
        this.code = code;
        this.msg = msg;
    }
}
