package com.eikb.qap.dto;

import java.time.OffsetDateTime;

public final class DocumentDtos {
    private DocumentDtos() {
    }

    public record DocumentResponse(
            Long id,
            String filename,
            String contentType,
            Long sizeBytes,
            String status,
            String errorMessage,
            OffsetDateTime createdAt
    ) {
    }
}
