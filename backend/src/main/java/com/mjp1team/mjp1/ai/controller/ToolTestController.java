package com.mjp1team.mjp1.ai.controller;

import com.mjp1team.mjp1.ai.tool.ResumeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ai/tool-test")
public class ToolTestController {
    private final ChatClient chatClient;

    public ToolTestController(ChatClient.Builder builder, ResumeTools resumeTools,
                              @Value("classpath:/prompts/tool-system.st") Resource systemPrompt) {
        this.chatClient = builder.clone()
                .defaultSystem(systemPrompt)
                .defaultTools(resumeTools)
                .build();
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> ask(@RequestParam(defaultValue = "") String q) {
        // 빈 질문은 LLM을 호출하지 않고 400 (비용 방지)
        if (q.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "질문(q)이 비어 있습니다."));
        }
        String answer = chatClient.prompt().user(q).call().content();
        return ResponseEntity.ok(Map.of("question", q, "answer", String.valueOf(answer)));
    }
}

