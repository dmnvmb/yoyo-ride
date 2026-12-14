package com.netcar.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT 令牌工具类
 */
@Component
public class JwtUtil {

    @Value("${netcar.jwt.secret}")
    private String secret;

    @Value("${netcar.jwt.expire}")
    private long expire;

    /** 生成令牌，role 取值 passenger / driver / admin */
    public String createToken(Integer userId, String role) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expire))
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    /** 解析令牌，非法或过期返回 null */
    public Claims parse(String token) {
        try {
            return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
        } catch (Exception e) {
            return null;
        }
    }
}
