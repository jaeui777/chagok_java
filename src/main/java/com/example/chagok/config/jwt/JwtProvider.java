package com.example.chagok.config.jwt;

import java.time.Instant;
import java.util.Date;
import java.util.Set;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtProvider {

    private static final Set<String> ALLOWED_ROLES =
            Set.of("ROLE_MEMBER", "ROLE_ADMIN");

    private final SecretKey secretKey;
    private final JwtParser jwtParser;
    private final long expirationMs;

    public JwtProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms}") long expirationMs) {

        if (expirationMs <= 0) {
            throw new IllegalArgumentException(
                    "JWT 유효시간은 0보다 커야 합니다.");
        }

        this.secretKey =
                Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;

        this.jwtParser = Jwts.parser()
                .verifyWith(secretKey)
                .require("tokenType", "ACCESS")
                .build();
    }

    // 로그인 성공 시 Access Token 생성
    public String createToken(Long id, String role) {

        if (id == null || id <= 0
                || !ALLOWED_ROLES.contains(role)) {
            throw new IllegalArgumentException(
                    "사용자 ID 또는 권한이 올바르지 않습니다.");
        }

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(id.toString())
                .claim("role", role)
                .claim("tokenType", "ACCESS")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expirationMs)))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    // 서명, 만료 시각, 사용자 정보를 검증
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }

    // 검증된 토큰에서 사용자 ID 조회
    public Long getId(String token) {
        return Long.valueOf(parseClaims(token).getSubject());
    }

    // 검증된 토큰에서 권한 조회
    public String getRole(String token) {
        return parseClaims(token).get("role", String.class);
    }

    private Claims parseClaims(String token) {

        Claims claims = jwtParser
                .parseSignedClaims(token)
                .getPayload();

        Long id = Long.valueOf(claims.getSubject());
        String role = claims.get("role", String.class);

        if (id <= 0
                || role == null
                || !ALLOWED_ROLES.contains(role)
                || claims.getExpiration() == null) {
            throw new IllegalArgumentException(
                    "토큰의 사용자 정보가 올바르지 않습니다.");
        }

        return claims;
    }
}