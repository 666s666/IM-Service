package com.yes.imservice.websocket;

import com.yes.imservice.enums.CloseCode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;

@Component
public class HeartbeatMonitor {
    private final ConnectionRegistry registry;

    public HeartbeatMonitor(ConnectionRegistry registry) {
        this.registry = registry;
    }

    @Scheduled(fixedDelay = 5000)
    public void sweep() {
        registry.sweep(s -> {
            try {
                s.close(new CloseStatus(CloseCode.SERVER_BEAT_TIMEOUT.getCode(), "heartbeat timeout"));
            } catch (Exception ignored) {

            }
        });
    }

}
