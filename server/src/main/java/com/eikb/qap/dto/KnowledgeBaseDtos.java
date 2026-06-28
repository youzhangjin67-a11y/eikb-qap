package com.eikb.qap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public final class KnowledgeBaseDtos {
    private KnowledgeBaseDtos() {
    }

    public record KnowledgeBaseRequest(
            @NotBlank @Size(max = 128) String name,
            @Size(max = 1000) String description
    ) {
    }

    public record KnowledgeBaseResponse(
            Long id,
            String name,
            String description,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
    }
}
