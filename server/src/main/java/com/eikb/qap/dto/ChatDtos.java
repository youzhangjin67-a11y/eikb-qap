package com.eikb.qap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;

public final class ChatDtos {
    private ChatDtos() {
    }

    public record CreateSessionRequest(@NotNull Long kbId, @Size(max = 255) String title) {
    }

    public record ChatSessionResponse(Long id, Long kbId, String title, OffsetDateTime createdAt) {
    }

    public record AskRequest(@NotBlank @Size(max = 4000) String question) {
    }

    public record Citation(Long chunkId, Long documentId, String filename, Integer chunkIndex, String content, Double score) {
    }

    public record AskResponse(String answer, List<Citation> citations, long latencyMs, int promptTokens, int completionTokens) {
    }

    public record ChatMessageResponse(
            Long id,
            String question,
            String answer,
            String citations,
            Long latencyMs,
            OffsetDateTime createdAt
    ) {
    }
}
