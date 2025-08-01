package com.example.evomanage.util;

import com.example.evomanage.domain.User;
import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT 工具类：生成、解析 Token
 */
@Component
public class JWTUtil {

    private static String secret;     // 从配置文件注入
    private static long expiration;   // 过期时间（毫秒）

    @Value("${jwt.secret}")
    public void setSecret(String s) {
        JWTUtil.secret = s;
    }

    @Value("${jwt.expiration}")
    public void setExpiration(long e) {
        JWTUtil.expiration = e;
    }

    /**
     * 生成 Token
     */
    public static String generateToken(User user) {
        Date nowDate = new Date();
        Date expireDate = new Date(nowDate.getTime() + expiration);
        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setSubject(user.getId().toString())
                .claim("username", user.getUsername())
                .claim("role", user.getRole())
                .setIssuedAt(nowDate)
                .setExpiration(expireDate)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    /**
     * 解析 Token
     */
    public static Claims getClaimsByToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw new RuntimeException("Token 已过期", e);
        } catch (UnsupportedJwtException | MalformedJwtException | SignatureException | IllegalArgumentException e) {
            throw new RuntimeException("Token 无效", e);
        }
    }

    /**
     * 从 Token 中获取用户 ID
     */
    public static Long getUserId(String token) {
        Claims claims = getClaimsByToken(token);
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 从 Token 中获取用户名
     */
    public static String getUsername(String token) {
        Claims claims = getClaimsByToken(token);
        return claims.get("username", String.class);
    }

    /**
     * 判断 Token 是否已过期
     */
    public static boolean isTokenExpired(String token) {
        Claims claims = getClaimsByToken(token);
        return claims.getExpiration().before(new Date());
    }
}
