package com.mjp1team.mjp1.ai.chat;

import com.mjp1team.mjp1.ai.chat.dto.ChatRequest;
import com.mjp1team.mjp1.ai.chat.dto.ChatResponse;
import com.mjp1team.mjp1.ai.tool.CurrentUserProvider;
import com.mjp1team.mjp1.ai.tool.JobSearchTools;
import com.mjp1team.mjp1.ai.tool.ResumeTools;
import com.mjp1team.mjp1.ai.tool.TalentRecommendTools;
import com.mjp1team.mjp1.ai.tool.TalentSearchTools;
import com.mjp1team.mjp1.ai.tool.dto.JobPostingSummary;
import com.mjp1team.mjp1.ai.tool.dto.TalentCard;
import com.mjp1team.mjp1.entity.Role;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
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

    static final int MEMORY_MESSAGES = 10;

    private final ChatMemory chatMemory = MessageWindowChatMemory.builder()
            .chatMemoryRepository(new InMemoryChatMemoryRepository())
            .maxMessages(MEMORY_MESSAGES)
            .build();

    private final ChatClient seekerClient;
    private final ChatClient recruiterClient;
    private final CurrentUserProvider currentUserProvider;

    public AiChatService(ChatClient.Builder builder,
                         ResumeTools resumeTools,
                         JobSearchTools jobSearchTools,
                         TalentSearchTools talentSearchTools,
                         TalentRecommendTools talentRecommendTools,
                         CurrentUserProvider currentUserProvider,
                         @Value("classpath:/prompts/tool-system.st") Resource seekerPrompt,
                         @Value("classpath:/prompts/recruiter-system.st") Resource recruiterPrompt) {
        this.seekerClient = builder.clone()
                .defaultSystem(seekerPrompt)
                .defaultTools(resumeTools, jobSearchTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
        this.recruiterClient = builder.clone()
                .defaultSystem(recruiterPrompt)
                .defaultTools(talentSearchTools, talentRecommendTools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
        this.currentUserProvider = currentUserProvider;
    }

    public ChatResponse chat(ChatRequest request) {
        String conversationId = request.conversationId() != null
                ? request.conversationId()
                : UUID.randomUUID().toString();

        List<JobPostingSummary> found = new ArrayList<>();
        List<TalentCard> talents = new ArrayList<>();
        ChatClient client = currentUserProvider.is(Role.RECRUITER) ? recruiterClient : seekerClient;
        String answer = client.prompt()
                .user(request.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID,
                        memoryKey(currentUserProvider.currentMemberId(), conversationId)))
                .toolContext(Map.of(
                        JobSearchTools.FOUND_POSTINGS, found,
                        TalentRecommendTools.FOUND_TALENTS, talents,
                        TalentRecommendTools.USER_MESSAGE, request.message()))
                .call()
                .content();

        return new ChatResponse(conversationId, String.valueOf(answer), toRefs(found), uniqueTalents(talents));
    }

    // 회원 ID 를 붙여 다른 회원이 같은 conversationId 를 보내도 대화가 섞이지 않게 한다
    static String memoryKey(Long memberId, String conversationId) {
        return memberId + ":" + conversationId;
    }

    private static List<ChatResponse.JobPostingRef> toRefs(List<JobPostingSummary> found) {
        Map<Long, ChatResponse.JobPostingRef> unique = new LinkedHashMap<>();
        for (JobPostingSummary p : found) {
            unique.putIfAbsent(p.jobPostingId(),
                    new ChatResponse.JobPostingRef(p.jobPostingId(), p.companyName(), p.title()));
        }
        return List.copyOf(unique.values());
    }

    private static List<TalentCard> uniqueTalents(List<TalentCard> talents) {
        Map<Long, TalentCard> unique = new LinkedHashMap<>();
        talents.forEach(t -> unique.putIfAbsent(t.resumeId(), t));
        return List.copyOf(unique.values());
    }
}
