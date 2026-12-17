package com.mjp1team.mjp1.ai.chat;

import com.mjp1team.mjp1.ai.chat.dto.ChatRequest;
import com.mjp1team.mjp1.ai.chat.dto.ChatResponse;
import com.mjp1team.mjp1.ai.tool.CurrentUserProvider;
import com.mjp1team.mjp1.ai.tool.JobSearchTools;
import com.mjp1team.mjp1.ai.tool.ResumeTools;
import com.mjp1team.mjp1.ai.tool.TalentSearchTools;
import com.mjp1team.mjp1.ai.tool.dto.JobPostingSummary;
import com.mjp1team.mjp1.entity.Role;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AiChatService {

    private final ChatClient seekerClient;
    private final ChatClient recruiterClient;
    private final CurrentUserProvider currentUserProvider;

    public AiChatService(ChatClient.Builder builder,
                         ResumeTools resumeTools,
                         JobSearchTools jobSearchTools,
                         TalentSearchTools talentSearchTools,
                         CurrentUserProvider currentUserProvider,
                         @Value("classpath:/prompts/tool-system.st") Resource seekerPrompt,
                         @Value("classpath:/prompts/recruiter-system.st") Resource recruiterPrompt) {
        this.seekerClient = builder.clone()
                .defaultSystem(seekerPrompt)
                .defaultTools(resumeTools, jobSearchTools)
                .build();
        this.recruiterClient = builder.clone()
                .defaultSystem(recruiterPrompt)
                .defaultTools(talentSearchTools)
                .build();
        this.currentUserProvider = currentUserProvider;
    }

    public ChatResponse chat(ChatRequest request) {
        String conversationId = request.conversationId() != null
                ? request.conversationId()
                : UUID.randomUUID().toString();

        List<JobPostingSummary> found = new ArrayList<>();
        ChatClient client = currentUserProvider.is(Role.RECRUITER) ? recruiterClient : seekerClient;
        String answer = client.prompt()
                .user(request.message())
                .toolContext(Map.of(JobSearchTools.FOUND_POSTINGS, found))
                .call()
                .content();

        return new ChatResponse(conversationId, String.valueOf(answer), toRefs(found));
    }

    private static List<ChatResponse.JobPostingRef> toRefs(List<JobPostingSummary> found) {
        Map<Long, ChatResponse.JobPostingRef> unique = new LinkedHashMap<>();
        for (JobPostingSummary p : found) {
            unique.putIfAbsent(p.jobPostingId(),
                    new ChatResponse.JobPostingRef(p.jobPostingId(), p.companyName(), p.title()));
        }
        return List.copyOf(unique.values());
    }
}
