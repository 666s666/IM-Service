package com.yes.imservice.enums;

import lombok.Data;
import lombok.Getter;
@Getter
public enum ErrorCode {
    BAD_REQUEST(40001, "参数错误"),
    UNAUTHORIZED(40101, "未登录/token无效或过期"),
    FORBIDDEN(40301, "无权限"),
    NOT_FOUND(40401, "资源不存在"),
    USERNAME_ALREADY_EXISTS(40901, "用户名已经存在"),
    MESSAGE_CONTENT_TOO_LONG(41001, "消息内容超限"),
    NOT_CONVERSATION_MEMBER(41002, "不是会话成员"),
    MESSAGE_ALREADY_RECALLED(41003, "消息已撤回"),
    RECALL_TIME_LIMIT_EXCEEDED(41004, "超过可撤回时限"),
    TOO_MANY_REQUESTS(42901, "请求过于频繁"),
    INTERNAL_SERVER_ERROR(50000, "服务器内部错误");

    @Getter
    private final int code;
    private final String msg;

    ErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public String getMessage() {
        return msg;
    }
}
