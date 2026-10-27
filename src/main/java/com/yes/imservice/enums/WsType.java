package com.yes.imservice.enums;


import lombok.Getter;

@Getter
public enum WsType {
    PING(Direction.UP), MSG_SEND(Direction.UP), MSG_RECV_ACK(Direction.UP),
    PONG(Direction.DOWN), READY(Direction.DOWN), MSG_ACK(Direction.DOWN),
    MSG_PUSH(Direction.DOWN), READ_NOTICE(Direction.DOWN),
    READ_REPORT(Direction.UP), MSG_RECALL(Direction.DOWN),
    ERROR(Direction.DOWN), KICK(Direction.DOWN), MSG_EDIT(Direction.DOWN), DRAFT_SYNC(Direction.DOWN);
    private final Direction direction;

    WsType(Direction direction) {
        this.direction = direction;
    }

    public static WsType parse(String raw) {
        try {
            return valueOf(raw);
        } catch (Exception e) {
            return null;
        }
    }

    public enum Direction {UP, DOWN}
}
