package com.mjp1team.mjp1.ai.controller;

import com.mjp1team.mjp1.ai.tool.CurrentUserProvider;
import com.mjp1team.mjp1.ai.tool.ResumeTools;
import com.mjp1team.mjp1.ai.tool.TalentSearchTools;
import com.mjp1team.mjp1.entity.Role;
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

    // 역할별로 ChatClient 를 따로 둔다 → LLM 은 자기 역할의 Tool 만 볼 수 있다 (1차 방어)
    private final ChatClient seekerClient;
    private final ChatClient recruiterClient;
    private final CurrentUserProvider currentUserProvider;

    public ToolTestController(ChatClient.Builder builder,
                              ResumeTools resumeTools,
                              TalentSearchTools talentSearchTools,
                              CurrentUserProvider currentUserProvider,
                              @Value("classpath:/prompts/tool-system.st") Resource seekerPrompt,
                              @Value("classpath:/prompts/recruiter-system.st") Resource recruiterPrompt) {
        this.seekerClient = builder.clone()
                .defaultSystem(seekerPrompt)
                .defaultTools(resumeTools)
                .build();
        this.recruiterClient = builder.clone()
                .defaultSystem(recruiterPrompt)
                .defaultTools(talentSearchTools)
                .build();
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> ask(@RequestParam(defaultValue = "") String q) {
        // 빈 질문은 LLM을 호출하지 않고 400 (비용 방지)
        if (q.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "질문(q)이 비어 있습니다."));
        }
        ChatClient client = currentUserProvider.is(Role.RECRUITER) ? recruiterClient : seekerClient;
        String answer = client.prompt().user(q).call().content();
        return ResponseEntity.ok(Map.of("question", q, "answer", String.valueOf(answer)));
    }
}
