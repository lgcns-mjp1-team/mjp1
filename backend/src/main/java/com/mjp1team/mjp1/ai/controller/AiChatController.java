package com.mjp1team.mjp1.ai.controller;

import com.mjp1team.mjp1.ai.chat.AiChatService;
import com.mjp1team.mjp1.ai.chat.dto.ChatRequest;
import com.mjp1team.mjp1.ai.chat.dto.ChatResponse;
import com.mjp1team.mjp1.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/chat")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SEEKER', 'RECRUITER')")
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping
    public ResponseEntity<ApiResponse<ChatResponse>> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(aiChatService.chat(request)));
    }
}
