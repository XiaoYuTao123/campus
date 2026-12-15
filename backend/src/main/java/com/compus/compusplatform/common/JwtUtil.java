package com.compus.compusplatform.common;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private SecretKey getKey() {
        //将secret转换为JJWT中的SecretKey对象
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId, String role) {
        return Jwts.builder()   //创建构造器
                .subject(String.valueOf(userId))
                .claim("role", role) //自定义字段：角色
                .issuedAt(new Date())   //签发时间：now
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getKey()) //用密钥签名
                .compact(); //打包成字符串
    }

    public Long getUserId(String token) {
        return Long.parseLong(
                Jwts.parser()   //创建解析器
                        .verifyWith(getKey()).build()
                        .parseSignedClaims(token)   //解析token
                        .getPayload().getSubject()  //取出载荷与id
        );
    }

    public String getRole(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }

    public boolean validate(String token) {
        try {
            Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}
