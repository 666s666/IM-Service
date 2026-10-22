package com.yes.imservice.websocket;

import com.yes.imservice.proj.entity.WsFrame;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class LocalPushRetryQueue implements PushRetryQueue {
    private static final long[] RETRY_DELAYS = {2000, 5000, 10000};
    private final Map<String, Pending> pendingMap = new ConcurrentHashMap<String, Pending>();
    @Autowired
    MessagePusher pusher;
    @Autowired
    ConnectionRegistry registry;

    @Override
    public void track(long userId, long conversationId, long seq, WsFrame frame) {
        pendingMap.put(key(userId, conversationId, seq), new Pending(userId, conversationId, seq, frame));
    }

    @Override
    public void ack(long userId, long conversationId, long seq) {
        pendingMap.remove(key(userId, conversationId, seq));
    }

    public void ack(long userId, long conversationId, long seq, Pending p) {
        pendingMap.remove(key(userId, conversationId, seq), p);
    }

    @Scheduled(fixedDelay = 1000)
    public void sweep() {
        long now = System.currentTimeMillis();
        for (Pending p : pendingMap.values()) {
            if (now < p.nextRetryAt) {
                continue;
            }
            if (registry.sessionsOf(p.userId).isEmpty()) {
                ack(p.userId, p.conversationId, p.seq, p);

            }
            pusher.pushToUser(p.userId, p.frame);
            p.retried++;
            if (p.retried >= RETRY_DELAYS.length) {
                ack(p.userId, p.conversationId, p.seq, p);
            } else {
                p.nextRetryAt = now + RETRY_DELAYS[p.retried];
            }
        }
    }

    private String key(long userId, long conversationId, long seq) {
        return userId + ":" + conversationId + ":" + seq;
    }

    private static class Pending {
        private final long userId;
        private final long conversationId;
        private final long seq;
        private final WsFrame frame;
        private int retried = 0;
        private long nextRetryAt;

        public Pending(long userId, long conversationId, long seq, WsFrame frame) {
            this.userId = userId;
            this.conversationId = conversationId;
            this.seq = seq;
            this.frame = frame;
            nextRetryAt = System.currentTimeMillis() + RETRY_DELAYS[0];
        }

    }


}
