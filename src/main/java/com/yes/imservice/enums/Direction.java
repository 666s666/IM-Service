package com.yes.imservice.enums;

import lombok.Getter;

@Getter
public enum Direction {
    FORWARD("forward"), BACKWARD("backward");
    private final String direction;

    Direction(String direction) {
        this.direction = direction;
    }
}
