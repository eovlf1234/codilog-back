package com.codilog.back.jwt;

import com.codilog.back.config.TokenExpiration;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey key;

    // 토큰 비밀키
    public JwtUtil(@Value("${jwt.secret.key}") String jwtSecretKey) {
        this.key = Keys.hmacShaKeyFor(
                jwtSecretKey.getBytes(StandardCharsets.UTF_8)
        );
    }

    // 토큰 생성
    public String createAccessToken(Long id) {

        Date now = new Date();

        return Jwts.builder()
                .subject(String.valueOf(id))                                                    // JWT 안에 로그인 저장
                .claim("type", "access")
                .issuedAt(now)                                                                  // 발급 시간
                .expiration(Date.from(now.toInstant().plus(TokenExpiration.ACCESS_TOKEN)))      // 만료시간(15분)
                .signWith(key)                                                                  // 비밀키로 서명
                .compact();                                                                     // JWT 문자열 생성
    }

    public String createRefreshToken(Long id) {

        Date now = new Date();

        return Jwts.builder()
                .subject(String.valueOf(id))
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(Date.from(now.toInstant().plus(TokenExpiration.REFRESH_TOKEN))) // 만료시간 (7일)
                .signWith(key)
                .compact();
    }

    // 토큰 속 아이디
    public Long getId(String token) {
        return Long.valueOf(
                Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject());
    }

    // 토큰 확인
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch(Exception e) {
            return false;
        }
    }
}