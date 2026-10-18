package com.yes.imservice.websocket;

import com.yes.imservice.proj.entity.WsFrame;
import org.springframework.web.socket.WebSocketSession;

public interface MessagePusher {
    void pushToSession(WebSocketSession session, WsFrame wsFrame);

    void pushToUser(Long userId, WsFrame wsFrame);
}
