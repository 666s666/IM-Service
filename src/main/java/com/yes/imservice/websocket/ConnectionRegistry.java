package com.yes.imservice.websocket;

import org.springframework.web.socket.WebSocketSession;

import java.util.List;
import java.util.function.Consumer;

public interface ConnectionRegistry {
    void register(Long userId, WebSocketSession session);
    void unregister(WebSocketSession session);
    Long ownOf(WebSocketSession session);
    List<WebSocketSession> sessionsOf(Long userId);
    void touch(WebSocketSession session);
    void sweep(Consumer<WebSocketSession> onExpired);
    int onlineCount();

}
