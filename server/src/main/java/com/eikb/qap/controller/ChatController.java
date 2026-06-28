package com.eikb.qap.controller;

import com.eikb.qap.dto.ChatDtos.AskRequest;
import com.eikb.qap.dto.ChatDtos.AskResponse;
import com.eikb.qap.dto.ChatDtos.ChatMessageResponse;
import com.eikb.qap.dto.ChatDtos.ChatSessionResponse;
import com.eikb.qap.dto.ChatDtos.CreateSessionRequest;
import com.eikb.qap.security.AuthUser;
import com.eikb.qap.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/sessions")
    public List<ChatSessionResponse> listSessions(@AuthenticationPrincipal AuthUser user) {
        return chatService.listSessions(user.id());
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public ChatSessionResponse createSession(
            @AuthenticationPrincipal AuthUser user,
            @Valid @RequestBody CreateSessionRequest request
    ) {
        return chatService.createSession(user.id(), request);
    }

    @PostMapping("/sessions/{sessionId}/ask")
    public AskResponse ask(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long sessionId,
            @Valid @RequestBody AskRequest request
    ) {
        return chatService.ask(user.id(), sessionId, request.question());
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public List<ChatMessageResponse> listMessages(@AuthenticationPrincipal AuthUser user, @PathVariable Long sessionId) {
        return chatService.listMessages(user.id(), sessionId);
    }
}
