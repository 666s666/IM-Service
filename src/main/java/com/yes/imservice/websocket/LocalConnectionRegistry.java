package com.yes.imservice.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

@Component
public class LocalConnectionRegistry implements ConnectionRegistry {
    private static final long IDLE_TIMEOUT = 90_000;
    private final Map<WebSocketSession, Long> lastBeat = new ConcurrentHashMap<>();
    private final Map<WebSocketSession, Long> owner = new ConcurrentHashMap<>();
    private final Map<Long, Set<WebSocketSession>> byUser = new ConcurrentHashMap<>();


    @Override
    public void register(Long userId, WebSocketSession session) {
        byUser.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
        owner.put(session, userId);
        touch(session);
    }

    @Override
    public void unregister(WebSocketSession session) {

        Long userId = owner.remove(session);
        if (userId != null) {
            lastBeat.remove(session);
            Set<WebSocketSession> t = byUser.get(userId);
            byUser.compute(userId,
                    (k, set) -> {
                        if (set == null) return null;
                        set.remove(session);
                        return set.isEmpty() ? null : set;
                    }
            );
        }


    }

    @Override
    public Long ownOf(WebSocketSession session) {
        return owner.getOrDefault(session, null);
    }

    @Override
    public List<WebSocketSession> sessionsOf(Long userId) {

        return new ArrayList<>(byUser.getOrDefault(userId, Collections.emptySet()));
    }

    @Override
    public void touch(WebSocketSession session) {
        lastBeat.put(session, System.currentTimeMillis());
    }

    @Override
    public void sweep(Consumer<WebSocketSession> onExpired) {
        long t = System.currentTimeMillis();
        List<WebSocketSession> expireds = new ArrayList<>();
        lastBeat.forEach((s, beat) -> {
            if (t - beat >= IDLE_TIMEOUT) {
                expireds.add(s);
            }
        });
        expireds.forEach(s -> {
            lastBeat.remove(s);
            onExpired.accept(s);
        });
    }

    @Override
    public int onlineCount() {
        return owner.size();
    }
}
