package com.eikb.qap.controller;

import com.eikb.qap.dto.DocumentDtos.DocumentResponse;
import com.eikb.qap.security.AuthUser;
import com.eikb.qap.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/kbs/{kbId}/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DocumentResponse upload(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long kbId,
            @RequestParam("file") MultipartFile file
    ) {
        return documentService.upload(user.id(), kbId, file);
    }

    @GetMapping
    public List<DocumentResponse> list(@AuthenticationPrincipal AuthUser user, @PathVariable Long kbId) {
        return documentService.list(user.id(), kbId);
    }
}
