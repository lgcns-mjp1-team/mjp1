package com.mjp1team.mjp1.chat;

import com.mjp1team.mjp1.ai.chat.AiChatService;
import com.mjp1team.mjp1.ai.chat.dto.ChatResponse;
import com.mjp1team.mjp1.ai.controller.AiChatController;
import com.mjp1team.mjp1.exception.GlobalExceptionHandler;
import com.openai.errors.OpenAIException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AiChatControllerTest {

    private static final String CONVERSATION_ID = "3f1c2a9e-7b1d-4c8e-9a51-0e6f2d7c4b10";

    private AiChatService aiChatService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        aiChatService = mock(AiChatService.class);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(new AiChatController(aiChatService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("정상 질문 → 200, data 에 conversationId·answer·jobPostings")
    void chat_ok() throws Exception {
        when(aiChatService.chat(any())).thenReturn(
                new ChatResponse(CONVERSATION_ID, "답변입니다.", List.of(), List.of()));

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"내 지원 현황 알려줘\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.conversationId").value(CONVERSATION_ID))
                .andExpect(jsonPath("$.data.answer").value("답변입니다."))
                .andExpect(jsonPath("$.data.jobPostings").isArray());
    }

    @Test
    @DisplayName("빈 질문 → 400 INVALID_INPUT, LLM 호출 안 함")
    void chat_blank() throws Exception {
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"));
        verifyNoInteractions(aiChatService);
    }

    @Test
    @DisplayName("500자 초과 → 400 INVALID_INPUT, LLM 호출 안 함")
    void chat_tooLong() throws Exception {
        String longMessage = "가".repeat(501);
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"" + longMessage + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"));
        verifyNoInteractions(aiChatService);
    }

    @Test
    @DisplayName("conversationId 가 UUID 형식이 아니면 → 400")
    void chat_badConversationId() throws Exception {
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"안녕\",\"conversationId\":\"other-user-1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_INPUT"));
        verifyNoInteractions(aiChatService);
    }

    @Test
    @DisplayName("LLM 호출 실패 → 502 AI_CALL_FAILED")
    void chat_aiFailed() throws Exception {
        when(aiChatService.chat(any())).thenThrow(new OpenAIException("rate limit"));

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"공고 추천해줘\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("AI_CALL_FAILED"));
    }
}
