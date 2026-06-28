package com.eikb.qap.controller;

import com.eikb.qap.dto.KnowledgeBaseDtos.KnowledgeBaseRequest;
import com.eikb.qap.dto.KnowledgeBaseDtos.KnowledgeBaseResponse;
import com.eikb.qap.security.AuthUser;
import com.eikb.qap.service.KnowledgeBaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/kbs")
public class KnowledgeBaseController {
    private final KnowledgeBaseService service;

    public KnowledgeBaseController(KnowledgeBaseService service) {
        this.service = service;
    }

    @GetMapping
    public List<KnowledgeBaseResponse> list(@AuthenticationPrincipal AuthUser user) {
        return service.list(user.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KnowledgeBaseResponse create(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody KnowledgeBaseRequest request) {
        return service.create(user.id(), request);
    }

    @PutMapping("/{kbId}")
    public KnowledgeBaseResponse update(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long kbId,
            @Valid @RequestBody KnowledgeBaseRequest request
    ) {
        return service.update(user.id(), kbId, request);
    }

    @DeleteMapping("/{kbId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser user, @PathVariable Long kbId) {
        service.delete(user.id(), kbId);
    }
}
