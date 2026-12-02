package com.tikit.rag.host;

import com.tikit.util.JWTProvider;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.util.function.Predicate;

/** RAG 서버 통신 전용 서비스 토큰 검증 */
public final class RagAccessTokenVerifier implements Predicate<String> {
    private final javax.crypto.SecretKey key;

    public RagAccessTokenVerifier(String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public boolean test(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return false;
        }
        try {
            var signed = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(authorization.substring(7));
            var claims = signed.getPayload();
            if (!"HS256".equals(signed.getHeader().getAlgorithm())
                    || claims.getExpiration() == null || claims.getIssuedAt() == null) {
                return false;
            }
            // RAG 서비스 토큰 타입 및 발급 대상 검증
            return JWTProvider.RAG_SERVICE_TOKEN_TYPE.equals(claims.get("tokenType", String.class)) && JWTProvider.RAG_SERVICE_SUBJECT.equals(claims.getSubject());
        } catch (JwtException | IllegalArgumentException | NullPointerException exception) {
            return false;
        }
    }
}
