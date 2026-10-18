package com.yes.imservice.websocket;


import com.yes.imservice.proj.entity.WsFrame;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
@Slf4j
public class LocalMessagePusher implements MessagePusher {
    private final ConnectionRegistry register;

    private final ObjectMapper objectMapper;

    public LocalMessagePusher(ConnectionRegistry register, ObjectMapper objectMapper) {
        this.register = register;
        this.objectMapper = objectMapper;
    }


    @Override
    public void pushToSession(WebSocketSession session, WsFrame wsFrame) {
        try {
            if (session.isOpen()) session.sendMessage(new TextMessage(objectMapper.writeValueAsString(wsFrame)));

        } catch (Exception e) {
            log.warn("推送失败 session:{}", session.getId(), e);
        }
    }

    public void pushToSession(WebSocketSession session, String wsFrame) {
        try {
            if (session.isOpen()) session.sendMessage(new TextMessage(wsFrame));

        } catch (Exception e) {
            log.warn("推送失败 session:{}", session.getId(), e);
        }
    }

    @Override
    public void pushToUser(Long userId, WsFrame wsFrame) {
        List<WebSocketSession> list = register.sessionsOf(userId);

        try {
            String json = objectMapper.writeValueAsString(wsFrame);
            list.forEach(s -> {
                pushToSession(s, json);
            });
        } catch (Exception e) {
            log.warn("解析失败:{}", wsFrame);


        }


    }
}
