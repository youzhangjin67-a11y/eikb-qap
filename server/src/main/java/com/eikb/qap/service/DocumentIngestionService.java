package com.eikb.qap.service;

import com.eikb.qap.entity.Document;
import com.eikb.qap.mapper.DocumentMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DocumentIngestionService {
    private final DocumentMapper documentMapper;
    private final DocumentParser documentParser;
    private final TextChunker textChunker;
    private final DashScopeClient dashScopeClient;
    private final VectorStoreService vectorStoreService;
    private final ObjectMapper objectMapper;

    public DocumentIngestionService(
            DocumentMapper documentMapper,
            DocumentParser documentParser,
            TextChunker textChunker,
            DashScopeClient dashScopeClient,
            VectorStoreService vectorStoreService,
            ObjectMapper objectMapper
    ) {
        this.documentMapper = documentMapper;
        this.documentParser = documentParser;
        this.textChunker = textChunker;
        this.dashScopeClient = dashScopeClient;
        this.vectorStoreService = vectorStoreService;
        this.objectMapper = objectMapper;
    }

    @Async
    public void processAsync(Long documentId, Long userId, Long kbId, String originalFilename, byte[] bytes) {
        try {
            String text = documentParser.parse(originalFilename, bytes);
            List<String> chunks = textChunker.split(text);
            for (int i = 0; i < chunks.size(); i++) {
                String chunk = chunks.get(i);
                List<Double> embedding = dashScopeClient.embed(chunk);
                String metadata = objectMapper.writeValueAsString(Map.of("source", originalFilename, "chunkIndex", i));
                vectorStoreService.insertChunk(userId, kbId, documentId, i, chunk, embedding, metadata);
            }
            updateStatus(documentId, "READY", null);
        } catch (Exception e) {
            updateStatus(documentId, "FAILED", e.getMessage());
        }
    }

    private void updateStatus(Long documentId, String status, String errorMessage) {
        Document document = new Document();
        document.setId(documentId);
        document.setStatus(status);
        document.setErrorMessage(errorMessage);
        documentMapper.updateById(document);
    }
}
