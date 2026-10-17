package com.yes.imservice.common;

import com.yes.imservice.context.UserContext;
import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.exception.BizException;
import com.yes.imservice.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor {

    @Autowired
    JwtUtils jwtUtils;
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler){
        if(!(handler instanceof HandlerMethod)){
            return true;
        }
        String auth = request.getHeader("Authorization");
        if(auth==null||!auth.startsWith("Bearer")){
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), ErrorCode.UNAUTHORIZED.getMessage());
        }

        String token = auth.substring(7);
        try{
            log.info("校验token:{}",token);
            Long userId = jwtUtils.parseUserId(token);
            UserContext.setUserId(userId);
            return true;
        }catch(Exception e){
            response.setStatus(401);
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(), ErrorCode.UNAUTHORIZED.getMessage());
        }
    }
    public void afterCompletion(HttpServletRequest request,HttpServletResponse response,Object handler,Exception e){
        UserContext.remove();

    }
}
