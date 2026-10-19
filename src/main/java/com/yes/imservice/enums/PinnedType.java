package com.yes.imservice.enums;

public enum PinnedType {
    YES(1), NO(0);
    private final int type;

    PinnedType(int type) {
        this.type = type;
    }
}
