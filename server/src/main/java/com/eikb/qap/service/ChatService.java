package com.eikb.qap.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eikb.qap.config.AppProperties;
import com.eikb.qap.dto.ChatDtos.AskResponse;
import com.eikb.qap.dto.ChatDtos.ChatMessageResponse;
import com.eikb.qap.dto.ChatDtos.ChatSessionResponse;
import com.eikb.qap.dto.ChatDtos.Citation;
import com.eikb.qap.dto.ChatDtos.CreateSessionRequest;
import com.eikb.qap.entity.ChatSession;
import com.eikb.qap.mapper.ChatSessionMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ChatService {
    private final ChatSessionMapper sessionMapper;
    private final KnowledgeBaseService knowledgeBaseService;
    private final DashScopeClient dashScopeClient;
    private final VectorStoreService vectorStoreService;
    private final AppProperties properties;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate jdbcTemplate;

    public ChatService(
            ChatSessionMapper sessionMapper,
            KnowledgeBaseService knowledgeBaseService,
            DashScopeClient dashScopeClient,
            VectorStoreService vectorStoreService,
            AppProperties properties,
            ObjectMapper objectMapper,
            JdbcTemplate jdbcTemplate
    ) {
        this.sessionMapper = sessionMapper;
        this.knowledgeBaseService = knowledgeBaseService;
        this.dashScopeClient = dashScopeClient;
        this.vectorStoreService = vectorStoreService;
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ChatSessionResponse> listSessions(Long userId) {
        return sessionMapper.selectList(new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getUserId, userId)
                        .orderByDesc(ChatSession::getUpdatedAt))
                .stream()
                .map(this::toSessionResponse)
                .toList();
    }

    public ChatSessionResponse createSession(Long userId, CreateSessionRequest request) {
        knowledgeBaseService.requireOwned(userId, request.kbId());
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setKbId(request.kbId());
        session.setTitle(StringUtils.hasText(request.title()) ? request.title() : "新会话");
        sessionMapper.insert(session);
        return toSessionResponse(session);
    }

    public AskResponse ask(Long userId, Long sessionId, String question) {
        ChatSession session = requireOwnedSession(userId, sessionId);
        long startedAt = System.currentTimeMillis();
        String rewrittenQuestion = rewriteQuestion(question);
        List<Double> queryEmbedding = dashScopeClient.embed(rewrittenQuestion);
        List<Citation> citations = vectorStoreService.search(userId, session.getKbId(), queryEmbedding, properties.getRag().getTopK());
        String prompt = buildPrompt(rewrittenQuestion, citations);
        String answer = dashScopeClient.chat(prompt);
        long latencyMs = System.currentTimeMillis() - startedAt;
        int promptTokens = roughTokenCount(prompt);
        int completionTokens = roughTokenCount(answer);
        persistMessage(userId, sessionId, question, answer, citations, latencyMs, promptTokens, completionTokens);
        // 首次提问时，用问题内容自动更新会话标题
        autoTitleFromFirstQuestion(session, question);
        return new AskResponse(answer, citations, latencyMs, promptTokens, completionTokens);
    }

    private void autoTitleFromFirstQuestion(ChatSession session, String question) {
        // 检查是否已有消息记录，如果没有则用问题作为标题
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM chat_message WHERE session_id = ?", Long.class, session.getId());
        if (count != null && count <= 1) {
            String title = question.length() > 20 ? question.substring(0, 20) + "..." : question;
            session.setTitle(title);
            sessionMapper.updateById(session);
        }
    }

    public List<ChatMessageResponse> listMessages(Long userId, Long sessionId) {
        requireOwnedSession(userId, sessionId);
        return jdbcTemplate.query("""
                        SELECT id, question, answer, citations::text AS citations, latency_ms, created_at
                        FROM chat_message
                        WHERE user_id = ? AND session_id = ?
                        ORDER BY created_at ASC
                        """,
                (rs, rowNum) -> new ChatMessageResponse(
                        rs.getLong("id"),
                        rs.getString("question"),
                        rs.getString("answer"),
                        rs.getString("citations"),
                        rs.getLong("latency_ms"),
                        rs.getObject("created_at", OffsetDateTime.class)
                ),
                userId, sessionId);
    }

    private ChatSession requireOwnedSession(Long userId, Long sessionId) {
        ChatSession session = sessionMapper.selectOne(new LambdaQueryWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .eq(ChatSession::getUserId, userId));
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Chat session not found");
        }
        return session;
    }

    private String rewriteQuestion(String question) {
        return question.trim();
    }

    private String buildPrompt(String question, List<Citation> citations) {
        StringBuilder builder = new StringBuilder();
        builder.append("请基于以下企业知识库片段回答问题。若片段不足以回答，请明确说明无法从知识库确认。\n\n");
        for (int i = 0; i < citations.size(); i++) {
            Citation citation = citations.get(i);
            builder.append("片段 ").append(i + 1)
                    .append("，来源：").append(citation.filename())
                    .append("，chunkId：").append(citation.chunkId())
                    .append("\n")
                    .append(citation.content())
                    .append("\n\n");
        }
        builder.append("问题：").append(question).append("\n回答：");
        return builder.toString();
    }

    private void persistMessage(
            Long userId,
            Long sessionId,
            String question,
            String answer,
            List<Citation> citations,
            long latencyMs,
            int promptTokens,
            int completionTokens
    ) {
        try {
            String citationsJson = objectMapper.writeValueAsString(citations);
            jdbcTemplate.update("""
                    INSERT INTO chat_message (user_id, session_id, question, answer, citations, latency_ms, prompt_tokens, completion_tokens)
                    VALUES (?, ?, ?, ?, CAST(? AS jsonb), ?, ?, ?)
                    """, userId, sessionId, question, answer, citationsJson, latencyMs, promptTokens, completionTokens);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to persist chat message", e);
        }
    }

    private int roughTokenCount(String text) {
        if (!StringUtils.hasText(text)) {
            return 0;
        }
        return Math.max(1, text.length() / 2);
    }

    private ChatSessionResponse toSessionResponse(ChatSession session) {
        return new ChatSessionResponse(session.getId(), session.getKbId(), session.getTitle(), session.getCreatedAt());
    }
}
