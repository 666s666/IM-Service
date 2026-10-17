package com.yes.imservice.common;

import com.yes.imservice.exception.BizException;
import com.yes.imservice.utils.JwtUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
@Component
public class WsHandShakeInterceptor implements HandshakeInterceptor {
    @Autowired
    JwtUtils jwtUtils;
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        String token = UriComponentsBuilder.fromUri(request.getURI()).build()
                .getQueryParams().getFirst("token");

        try{
            Long userId = jwtUtils.parseUserId(token);
            attributes.put("userId",userId);
            return true;
        }catch(BizException e) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;

        }

    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, @Nullable Exception exception) {

    }
}
