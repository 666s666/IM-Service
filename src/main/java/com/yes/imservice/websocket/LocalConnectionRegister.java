package com.yes.imservice.websocket;

import org.springframework.web.socket.WebSocketSession;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class LocalConnectionRegister implements ConnectionRegistry{
   private static final long IDLE_TIMEOUT = 90_000;
  private Map<WebSocketSession,Long> lastBeat = new ConcurrentHashMap<>();
  private Map<WebSocketSession,Long> owner =new ConcurrentHashMap<>();
  private Map<Long, Set<WebSocketSession>> byUser = new ConcurrentHashMap<>();


    @Override
    public void register(Long userId, WebSocketSession session) {
          byUser.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
      owner.put(session,userId);
      touch(session);
    }

    @Override
    public void unregister(WebSocketSession session) {

    }

    @Override
    public Long ownOf(WebSocketSession session) {
        return 0L;
    }

    @Override
    public List<WebSocketSession> sessionsOf(Long userId) {
        return List.of();
    }

    @Override
    public void touch(WebSocketSession session) {
        lastBeat.put(session,System.currentTimeMillis());
    }

    @Override
    public void sweep(Consumer<WebSocketSession> onExpired) {

    }

    @Override
    public int onlineCount() {
        return 0;
    }
}
