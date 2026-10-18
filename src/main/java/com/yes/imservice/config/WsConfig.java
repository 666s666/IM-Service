package com.yes.imservice.config;

import com.yes.imservice.common.WsHandShakeInterceptor;
import com.yes.imservice.websocket.ImWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableScheduling
@EnableWebSocket
public class WsConfig implements WebSocketConfigurer {
    private final ImWebSocketHandler handler;
    private final WsHandShakeInterceptor interceptor;

    public WsConfig(ImWebSocketHandler handler, WsHandShakeInterceptor interceptor) {
        this.handler = handler;
        this.interceptor = interceptor;
    }

    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws").addInterceptors(interceptor).setAllowedOriginPatterns("*");
    }
}
