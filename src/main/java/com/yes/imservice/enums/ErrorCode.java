package com.yes.imservice.enums;

public enum ErrorCode {
    BAD_REQUEST(40001,"参数错误"),
    UNAUTHORIZED(40101,"未登录/token无效或过期");


    private final int code;
   private final String msg;

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
    public int getCode() { return code; }

    public String getMessage() { return msg ; }
}
