package com.yes.imservice.utils;

import com.yes.imservice.enums.ErrorCode;
import com.yes.imservice.exception.BizException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtils {
    @Value("${im.jwt.secret}")
    private  String secret;
    @Value("${im.jwt.expire-hours}")
    private long expire;
    public SecretKey key(){
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
    public String create(Long userId,String username){
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username",username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expire*3600_000))
                .signWith(key())
                .compact();
    }
    public Long parseUserId(String token){
        try{
            return Long.valueOf(Jwts.parser()
                    .verifyWith(key())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject()
            );
        }catch(BizException e){
            throw new BizException(ErrorCode.UNAUTHORIZED.getCode(),ErrorCode.UNAUTHORIZED.getMessage());
        }

    }
}
