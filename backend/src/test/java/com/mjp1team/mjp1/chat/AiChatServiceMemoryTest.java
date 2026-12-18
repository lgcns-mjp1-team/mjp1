package com.mjp1team.mjp1.chat;

import com.mjp1team.mjp1.ai.chat.AiChatService;
import com.mjp1team.mjp1.ai.chat.dto.ChatRequest;
import com.mjp1team.mjp1.ai.tool.CurrentUserProvider;
import com.mjp1team.mjp1.ai.tool.JobSearchTools;
import com.mjp1team.mjp1.ai.tool.ResumeTools;
import com.mjp1team.mjp1.ai.tool.TalentRecommendTools;
import com.mjp1team.mjp1.ai.tool.TalentSearchTools;
import com.mjp1team.mjp1.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.core.io.ByteArrayResource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiChatServiceMemoryTest {

    private static final String CONVERSATION_ID = "11111111-1111-1111-1111-111111111111";

    private ChatModel chatModel;
    private CurrentUserProvider currentUserProvider;
    private AiChatService service;

    @BeforeEach
    void setUp() {
        chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ToolCallingChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("어느 공고 기준으로 추천할까요?")))));

        currentUserProvider = mock(CurrentUserProvider.class);
        when(currentUserProvider.is(Role.RECRUITER)).thenReturn(true);

        service = new AiChatService(
                ChatClient.builder(chatModel),
                mock(ResumeTools.class),
                mock(JobSearchTools.class),
                mock(TalentSearchTools.class),
                mock(TalentRecommendTools.class),
                currentUserProvider,
                new ByteArrayResource("구직자 프롬프트".getBytes()),
                new ByteArrayResource("채용자 프롬프트".getBytes()));
    }

    private List<String> lastPromptTexts() {
        ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel, atLeastOnce()).call(captor.capture());
        return captor.getValue().getInstructions().stream().map(Message::getText).toList();
    }

    @Test
    @DisplayName("같은 회원·같은 대화면 이전 질문과 답변을 함께 보낸다")
    void sameMemberSameConversation_keepsHistory() {
        when(currentUserProvider.currentMemberId()).thenReturn(1L);

        service.chat(new ChatRequest("맞춤 인재 추천해 줘", CONVERSATION_ID));
        service.chat(new ChatRequest("1번", CONVERSATION_ID));

        assertThat(lastPromptTexts()).contains("맞춤 인재 추천해 줘", "어느 공고 기준으로 추천할까요?", "1번");
    }

    @Test
    @DisplayName("다른 회원이 같은 conversationId 를 보내도 남의 대화를 이어받지 않는다")
    void otherMemberSameConversation_isolated() {
        when(currentUserProvider.currentMemberId()).thenReturn(1L);
        service.chat(new ChatRequest("맞춤 인재 추천해 줘", CONVERSATION_ID));

        when(currentUserProvider.currentMemberId()).thenReturn(2L);
        service.chat(new ChatRequest("1번", CONVERSATION_ID));

        assertThat(lastPromptTexts()).contains("1번").doesNotContain("맞춤 인재 추천해 줘");
    }

    @Test
    @DisplayName("conversationId 가 없으면 새 대화로 시작한다")
    void newConversation_noHistory() {
        when(currentUserProvider.currentMemberId()).thenReturn(1L);
        service.chat(new ChatRequest("맞춤 인재 추천해 줘", CONVERSATION_ID));

        service.chat(new ChatRequest("Java 2년 이상 인재 찾아줘", null));

        assertThat(lastPromptTexts()).contains("Java 2년 이상 인재 찾아줘").doesNotContain("맞춤 인재 추천해 줘");
    }
}
