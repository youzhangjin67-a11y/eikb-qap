package com.eikb.qap.service;

import com.eikb.qap.config.AppProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Component
public class DashScopeClient {
    private static final int MOCK_DIMENSIONS = 1536;

    private final AppProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public DashScopeClient(AppProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .baseUrl(properties.getDashscope().getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @PostConstruct
    public void logConfig() {
        String apiKey = properties.getDashscope().getApiKey();
        if (StringUtils.hasText(apiKey)) {
            System.out.println("[DashScope] API Key loaded: " + apiKey.substring(0, 6) + "****" + apiKey.substring(apiKey.length() - 4));
            System.out.println("[DashScope] Chat model: " + properties.getDashscope().getChatModel());
            System.out.println("[DashScope] Embedding model: " + properties.getDashscope().getEmbeddingModel());
        } else {
            System.out.println("[DashScope] WARNING: API Key is EMPTY, using mock mode!");
            System.out.println("[DashScope] env DASHSCOPE_API_KEY = " + System.getenv("DASHSCOPE_API_KEY"));
            System.out.println("[DashScope] sys DASHSCOPE_API_KEY = " + System.getProperty("DASHSCOPE_API_KEY"));
        }
    }

    public List<Double> embed(String text) {
        if (!StringUtils.hasText(properties.getDashscope().getApiKey())) {
            return mockEmbedding(text);
        }
        Map<String, Object> body = Map.of(
                "model", properties.getDashscope().getEmbeddingModel(),
                "input", Map.of("texts", List.of(text))
        );
        String response = restClient.post()
                .uri("/api/v1/services/embeddings/text-embedding/text-embedding")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getDashscope().getApiKey())
                .body(body)
                .retrieve()
                .body(String.class);
        try {
            JsonNode embeddings = objectMapper.readTree(response).path("output").path("embeddings");
            JsonNode embedding = embeddings.get(0).path("embedding");
            List<Double> vector = new ArrayList<>(embedding.size());
            embedding.forEach(value -> vector.add(value.asDouble()));
            return vector;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse DashScope embedding response", e);
        }
    }

    public String chat(String prompt) {
        if (!StringUtils.hasText(properties.getDashscope().getApiKey())) {
            return "当前未配置 DASHSCOPE_API_KEY，系统已使用本地演示模式。以下是基于召回片段生成的示例回答：\n\n" + promptSummary(prompt);
        }
        Map<String, Object> body = Map.of(
                "model", properties.getDashscope().getChatModel(),
                "input", Map.of("messages", List.of(
                        Map.of("role", "system", "content", "你是企业知识库问答助手，必须基于给定上下文回答，并在信息不足时说明无法从知识库确认。"),
                        Map.of("role", "user", "content", prompt)
                ))
        );
        String response = restClient.post()
                .uri("/api/v1/services/aigc/text-generation/generation")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getDashscope().getApiKey())
                .body(body)
                .retrieve()
                .body(String.class);
        try {
            return objectMapper.readTree(response).path("output").path("text").asText();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse DashScope chat response", e);
        }
    }

    private List<Double> mockEmbedding(String text) {
        String digest = sha256(text == null ? "" : text);
        List<Double> vector = new ArrayList<>(MOCK_DIMENSIONS);
        for (int i = 0; i < MOCK_DIMENSIONS; i++) {
            int index = (i * 2) % digest.length();
            int value = Integer.parseInt(digest.substring(index, index + 2), 16);
            vector.add((value / 255.0) - 0.5);
        }
        return vector;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private String promptSummary(String prompt) {
        int maxLength = Math.min(prompt.length(), 600);
        return prompt.substring(0, maxLength) + (prompt.length() > maxLength ? "..." : "");
    }
}
