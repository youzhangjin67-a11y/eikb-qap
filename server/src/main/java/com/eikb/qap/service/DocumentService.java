package com.eikb.qap.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eikb.qap.dto.DocumentDtos.DocumentResponse;
import com.eikb.qap.entity.Document;
import com.eikb.qap.mapper.DocumentMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class DocumentService {
    private final DocumentMapper documentMapper;
    private final KnowledgeBaseService knowledgeBaseService;
    private final DocumentIngestionService documentIngestionService;

    public DocumentService(
            DocumentMapper documentMapper,
            KnowledgeBaseService knowledgeBaseService,
            DocumentIngestionService documentIngestionService
    ) {
        this.documentMapper = documentMapper;
        this.knowledgeBaseService = knowledgeBaseService;
        this.documentIngestionService = documentIngestionService;
    }

    public DocumentResponse upload(Long userId, Long kbId, MultipartFile file) {
        knowledgeBaseService.requireOwned(userId, kbId);
        Document document = new Document();
        document.setUserId(userId);
        document.setKbId(kbId);
        document.setFilename(file.getOriginalFilename());
        document.setContentType(file.getContentType());
        document.setSizeBytes(file.getSize());
        document.setStatus("PROCESSING");
        documentMapper.insert(document);
        try {
            documentIngestionService.processAsync(document.getId(), userId, kbId, file.getOriginalFilename(), file.getBytes());
        } catch (Exception e) {
            updateStatus(document.getId(), "FAILED", e.getMessage());
        }
        return toResponse(document);
    }

    public List<DocumentResponse> list(Long userId, Long kbId) {
        knowledgeBaseService.requireOwned(userId, kbId);
        return documentMapper.selectList(new LambdaQueryWrapper<Document>()
                        .eq(Document::getUserId, userId)
                        .eq(Document::getKbId, kbId)
                        .orderByDesc(Document::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void updateStatus(Long documentId, String status, String errorMessage) {
        Document document = new Document();
        document.setId(documentId);
        document.setStatus(status);
        document.setErrorMessage(errorMessage);
        documentMapper.updateById(document);
    }

    private DocumentResponse toResponse(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getFilename(),
                document.getContentType(),
                document.getSizeBytes(),
                document.getStatus(),
                document.getErrorMessage(),
                document.getCreatedAt()
        );
    }
}
