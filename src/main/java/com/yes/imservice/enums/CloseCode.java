package com.yes.imservice.enums;

import lombok.Getter;

@Getter
public enum CloseCode {
    TOKEN_INVALID(4401), SERVER_BEAT_TIMEOUT(4408), NORMAL_CLOSE(1000);
    int code;

    CloseCode(int code) {
        this.code = code;
    }
}
