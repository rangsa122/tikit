package com.tikit.rag.remote;

import com.tikit.util.JWTProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.support.ResourcePropertySource;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

import static org.assertj.core.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RAG_PUBLIC_API_LIVE_TEST", matches = "true")
class RagPublicGatewayLiveTest {
    @Test
    void serviceTokenWorksThroughGatewayAndAnonymousRequestsAreBlocked() throws Exception {
        // 공용 RAG 서버 주소 조회
        var environment = new StandardEnvironment();
        environment.getPropertySources().addLast(new ResourcePropertySource("classpath:application.properties"));
        var baseUrl = System.getenv().getOrDefault("RAG_PUBLIC_BASE_URL", environment.getProperty("rag.remote.base-url"));

        // 공용 호스트의 비인증 요청 및 관리 API 접근 차단 확인
        try (var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()) {
            var anonymous = http.send(HttpRequest.newBuilder(URI.create(baseUrl + "/api/v1/rag/questions"))
                    .timeout(Duration.ofSeconds(20)).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(anonymous.statusCode()).isEqualTo(401);
            var management = http.send(HttpRequest.newBuilder(URI.create(baseUrl + "/api/tags"))
                    .timeout(Duration.ofSeconds(20)).GET().build(), HttpResponse.BodyHandlers.ofString());
            assertThat(management.statusCode()).isEqualTo(404);
        }

        // RAG 전용 인증 키 조회
        String secret = System.getenv("RAG_SERVICE_SECRET");

        if (secret == null || secret.isBlank()) {
            var properties = new Properties();

            try (var input = Files.newBufferedReader(Path.of("src/main/resources/secrets.properties"), StandardCharsets.UTF_8)) {
                properties.load(input);
            }
            secret = properties.getProperty("RAG_SERVICE_SECRET");
        }

        assertThat(secret).as("RAG 서비스 인증 키 설정 여부").isNotBlank();

        // 테스트 전용 회원 인증 키
        var memberSecret = "test-only-member-auth-secret-1234567890";

        // 회원 인증 키와 RAG 인증 키 분리
        var jwtProvider = new JWTProvider();

        ReflectionTestUtils.setField(jwtProvider, "secret", memberSecret);
        ReflectionTestUtils.setField(jwtProvider, "ragServiceSecret", secret);
        ReflectionTestUtils.invokeMethod(jwtProvider, "init");

        // 원격 연결 및 응답 타임아웃 설정
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(300000);

        var client = new RemoteRagQuestionClient(RestClient.builder().baseUrl(baseUrl)
                .requestFactory(factory).build(),jwtProvider);
        var response = client.answer("예매를 취소하면 수수료가 얼마인가요?");
        assertThat(response.answer()).contains("0원");
        assertThat(response.sources()).anySatisfy(source -> assertThat(source.documentId()).isEqualTo("fixture-refund-v1"));
        System.out.println("Gateway answer: " + response.answer());
        System.out.println("Gateway sources: " + response.sources());
        System.out.println("Anonymous request=401; Ollama management=404; authenticated inference=OK");
    }
}
