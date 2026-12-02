package com.tikit.util;


import com.tikit.auth.entity.Member;
import com.tikit.auth.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class JWTProviderTest {

    // 테스트 전용 RAG 인증 키
    private static final String RAG_SERVICE_SECRET = "tikit-rag-service-test-secret-only-1234567890";

    private JWTProvider jwtProvider;
    private Member member;

    @BeforeEach
    void setup() {
        jwtProvider = new JWTProvider();

        // @Value 대신 secret 주입
        ReflectionTestUtils.setField(
                jwtProvider,
                "secret",
                "2sdgfdsk5342usdfjgnhsdfgi43512312312"
        );

        // RAG 서비스 전용 인증 키 주입
        ReflectionTestUtils.setField(
                jwtProvider,
                "ragServiceSecret",
                RAG_SERVICE_SECRET
        );

        // init 메서드 호출로 secretKey 초기화
        ReflectionTestUtils.invokeMethod(jwtProvider, "init");

        // member 초기화
        member = Member.create(
                "test@example.com",
                "encodedPassword",
                "tester"
                , Role.MEMBER
        );

        ReflectionTestUtils.setField(member, "id", 1L);
    }

    @Test
    @DisplayName("AccessToken 내에 정보 확인")
    void generate_access_token() throws Exception {
        // given
        // setup에서 이미 셋팅

        // when
        String at = jwtProvider.generateAccessToken(member);

        // then
        Claims claims = jwtProvider.getClaims(at);

        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.get("roleName", String.class)).isEqualTo(Role.MEMBER.toString());
        assertThat(claims.get("tokenType", String.class)).isEqualTo("ACCESS");
        assertThat(claims.getExpiration().getTime() - claims.getIssuedAt().getTime()).isEqualTo(10L * 60 * 1000);
    }


    @Test
    @DisplayName("RAG 서비스 전용 토큰 정보 확인")
    void generate_rag_service_token() {
        String token = jwtProvider.generateRagServiceToken();

        // RAG 전용 인증 키로 토큰 검증
        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(RAG_SERVICE_SECRET.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getSubject()).isEqualTo(JWTProvider.RAG_SERVICE_SUBJECT);

        assertThat(claims.get("tokenType", String.class)).isEqualTo(JWTProvider.RAG_SERVICE_TOKEN_TYPE);

        assertThat(claims.getExpiration().getTime()
                - claims.getIssuedAt().getTime())
                .isEqualTo(60_000L);
    }

    @Test
    @DisplayName("회원 인증 키로 RAG 서비스 토큰 검증 실패")
    void reject_rag_token_with_member_secret() {
        String token = jwtProvider.generateRagServiceToken();

        assertThatThrownBy(() -> jwtProvider.getClaims(token)).isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("RAG 인증 키 미설정 시 서비스 토큰 발급 실패")
    void reject_rag_token_without_secret() {
        ReflectionTestUtils.setField(jwtProvider, "ragServiceSecret", "");

        assertThatThrownBy(() -> jwtProvider.generateRagServiceToken()).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("회원 인증 키와 RAG 인증 키 중복 시 발급 실패")
    void reject_duplicate_secret() {
        ReflectionTestUtils.setField(
                jwtProvider,
                "ragServiceSecret",
                ReflectionTestUtils.getField(jwtProvider, "secret")
        );

        assertThatThrownBy(() -> jwtProvider.generateRagServiceToken()).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("기존 Refresh Token 발급 및 검증 정상 동작")
    void generate_refresh_token() {
        String token = jwtProvider.generateRefreshToken(member);

        Claims claims = jwtProvider.getClaims(token);

        assertThat(claims.getSubject()).isEqualTo("1");

        assertThat(claims.get("tokenType", String.class)).isEqualTo("REFRESH");

        assertThat(claims.getExpiration().getTime()
                - claims.getIssuedAt().getTime())
                .isEqualTo(60L * 60 * 1000);
    }





}
