package com.knowledgegraph.common.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    // 至少256bits
    private final String SECRET_STRING = "knowledge_graph_secret_key_1234567890_webclass_lyxz";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private final long EXPIRATION_TIME = 1000 * 60 * 60 * 10; // 10 hours

    // 指定用户名和用户ID生成JWT令牌
    public String genToken(String username, Long userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        return createToken(claims, username);
    }

    // 保持旧方法兼容，但建议尽快迁移
    public String genToken(String username) {
        return genToken(username, null);
    }

    // 构建包含声明，主题，签发时间，过期时间的JWT令牌
    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    // 验证令牌是否有效
    public Boolean valiToken(String token, String username) {
        final String extractedUsername = exName(token);
        return (extractedUsername.equals(username) && !tokenEx(token));
    }

    // 验证令牌格式和有效期，不校验用户名（用于通用拦截器）
    public boolean validateToken(String token) {
        try {
            return !tokenEx(token);
        } catch (Exception e) {
            return false;
        }
    }

    // 从令牌中提取用户名
    public String exName(String token) {
        return exClaim(token, Claims::getSubject);
    }

    // 从令牌中提取用户ID
    public Long getUserId(String token) {
        Claims claims = exAllClaims(token);
        return claims.get("userId", Long.class);
    }

    // 从令牌中提取过期时间
    public Date exTime(String token) {
        return exClaim(token, Claims::getExpiration);
    }

    // 提取所有声明
    public <T> T exClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = exAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 解析所有声明
    private Claims exAllClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }

    // 验证令牌是否过期
    private Boolean tokenEx(String token) {
        return exTime(token).before(new Date());
    }
}
