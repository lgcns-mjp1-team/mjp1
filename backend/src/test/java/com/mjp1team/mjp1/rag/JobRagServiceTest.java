package com.mjp1team.mjp1.rag;

import com.mjp1team.mjp1.ai.rag.JobRagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
class JobRagServiceTest {

    @Autowired
    private JobRagService jobRagService;

    // RAG 챗봇 응답 테스트
    @Test
    void askTest() {

        String question = """
                저는 Java와 Spring Boot를 사용할 수 있고
                경력은 2년입니다.
                적합한 채용공고를 추천해주세요.
                """;

        String answer = jobRagService.ask(question);

        System.out.println("===== 사용자 질문 =====");
        System.out.println(question);

        System.out.println("===== AI 답변 =====");
        System.out.println(answer);

        assertNotNull(answer);
        assertFalse(answer.isBlank());
    }
}
