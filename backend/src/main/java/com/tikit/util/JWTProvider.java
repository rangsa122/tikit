package com.tikit.util;

import com.tikit.auth.entity.Member;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

import java.nio.charset.StandardCharsets;

@Component
public class JWTProvider {

    @Value("${jwt.secret}")
    private String secret;

    // RAG 서버 통신 전용 인증 키
    @Value("${rag.service.secret:}")
    private String ragServiceSecret;

    private SecretKey secretKey;
    public static final String RAG_SERVICE_TOKEN_TYPE = "RAG_SERVICE";
    public static final String RAG_SERVICE_SUBJECT = "tikit-rag-backend";

    private static final long ACCESS_TOKEN_EXPIRATION_MILLIS = 10L * 60 * 1000; // 10분
    private static final long REFRESH_TOKEN_EXPIRATION_MILLIS = 60L * 60 * 1000; // 60분

    @PostConstruct
    private void init() {
        secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateAccessToken(Member member) {
        Date now = new Date() ;
        Date expire = new Date(now.getTime() + (long) ACCESS_TOKEN_EXPIRATION_MILLIS);

        return Jwts.builder()
                .subject(member.getId().toString())
                .claim("roleName", member.getRole().toString())
                .claim("tokenType", "ACCESS")
                .claim("credentialsVersion", member.getCredentialsVersion())
                .issuedAt(now)
                .expiration(expire)
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    // RAG 서버 통신 전용 토큰 발급
    public String generateRagServiceToken() {
        // RAG 인증 키 설정 여부 확인
        if (ragServiceSecret == null || ragServiceSecret.isBlank()) {
            throw new IllegalStateException("RAG_SERVICE_SECRET is not configured");
        }

        // 회원 인증 키와 RAG 인증 키 중복 방지
        if (ragServiceSecret.equals(secret)) {
            throw new IllegalStateException("RAG_SERVICE_SECRET must differ from JWT_SECRET");
        }

        // RAG 서비스 전용 서명 키 생성
        SecretKey ragSecretKey = Keys.hmacShaKeyFor(ragServiceSecret.getBytes(StandardCharsets.UTF_8));

        Date now = new Date();

        return Jwts.builder()
                .subject(RAG_SERVICE_SUBJECT)
                .claim("tokenType", RAG_SERVICE_TOKEN_TYPE)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + 60_000))
                .signWith(ragSecretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String generateRefreshToken(Member member) {
        Date now = new Date() ;
        Date expire = new Date(now.getTime() + (long) REFRESH_TOKEN_EXPIRATION_MILLIS);

        return Jwts.builder()
                .subject(member.getId().toString())
                .claim("tokenType", "REFRESH")
                .claim("credentialsVersion", member.getCredentialsVersion())
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(expire)
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isExpired(String token) {
        try {
            getClaims(token);
            return false;
        } catch (ExpiredJwtException e) {
            return true;
        }
    }

}
