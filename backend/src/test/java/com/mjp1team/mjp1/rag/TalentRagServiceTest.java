package com.mjp1team.mjp1.rag;

import com.mjp1team.mjp1.ai.rag.TalentRagService;
import com.mjp1team.mjp1.ai.rag.dto.TalentRecommendation;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TalentRagServiceTest {

    private VectorStore vectorStore;
    private ResumeRepository resumeRepository;
    private TalentRagService service;
    private ChatClient chatClient;
    private JobPosting posting;

    @BeforeEach
    void setUp() {
        vectorStore = mock(VectorStore.class);
        resumeRepository = mock(ResumeRepository.class);

        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ChatClient.Builder cloned = mock(ChatClient.Builder.class);
        chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(builder.clone()).thenReturn(cloned);
        when(cloned.defaultSystem(anyString())).thenReturn(cloned);
        when(cloned.build()).thenReturn(chatClient);
        when(chatClient.prompt().user(anyString()).call().content()).thenReturn("요구 기술 Java 보유");

        when(resumeRepository.count()).thenReturn(30L);
        when(resumeRepository.findById(anyLong())).thenReturn(Optional.empty());

        service = new TalentRagService(vectorStore, resumeRepository, builder);

        posting = mock(JobPosting.class);
        when(posting.getTitle()).thenReturn("백엔드 개발자");
        when(posting.getJobCategory()).thenReturn("백엔드");
        when(posting.getRequiredSkills()).thenReturn("Java, Spring");
        when(posting.getMinCareerYears()).thenReturn(3);
        when(posting.getLocation()).thenReturn("서울");
    }

    private Resume resume(long id, int careerYears, boolean isPublic) {
        Resume resume = mock(Resume.class);
        when(resume.getId()).thenReturn(id);
        when(resume.getDesiredJob()).thenReturn("백엔드");
        when(resume.getSkills()).thenReturn("Java, Spring");
        when(resume.getCareerYears()).thenReturn(careerYears);
        when(resume.getDesiredLocation()).thenReturn("서울");
        when(resume.isPublic()).thenReturn(isPublic);
        when(resumeRepository.findById(id)).thenReturn(Optional.of(resume));
        return resume;
    }

    private static Document chunk(Long resumeId, double score) {
        Map<String, Object> metadata = resumeId == null
                ? Map.of("collection", "resumes")
                : Map.of("collection", "resumes", "resumeId", resumeId.toString());
        return Document.builder().text("이력서").metadata(metadata).score(score).build();
    }

    @Test
    @DisplayName("비공개·중복·ID 없는 청크를 빼고, 경력을 충족한 인재를 먼저 추천한다")
    void recommend_filtersAndRanks() {
        Resume junior = resume(1L, 0, true);
        Resume senior = resume(2L, 3, true);
        resume(3L, 5, false);
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(
                chunk(1L, 0.9), chunk(1L, 0.9), chunk(3L, 0.9), chunk(null, 0.9), chunk(2L, 0.8)));

        List<TalentRecommendation> result = service.recommend(posting);

        assertThat(result).extracting(TalentRecommendation::resume).containsExactly(senior, junior);
        assertThat(result).extracting(TalentRecommendation::recommendationReason)
                .containsOnly("요구 기술 Java 보유");
    }

    @Test
    @DisplayName("추천 이유 생성 시 일치 기술과 부족 경력을 계산해 넘긴다")
    void recommend_reasonPromptHasComparison() {
        Resume junior = resume(1L, 0, true);
        when(junior.getSkills()).thenReturn("java, Docker");
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(chunk(1L, 0.9)));

        service.recommend(posting);

        ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
        verify(chatClient.prompt(), atLeastOnce()).user(prompt.capture());
        assertThat(prompt.getValue())
                .contains("일치하는 요구 기술: Java\n", "부족한 경력: 3년", "[인재 이력서]");
    }

    @Test
    @DisplayName("이력서 컬렉션만 검색하고 최대 3명까지 추천한다")
    void recommend_searchesResumesAndLimits() {
        List<Document> chunks = IntStream.rangeClosed(1, 8)
                .mapToObj(i -> {
                    resume(i, 3, true);
                    return chunk((long) i, 0.5);
                })
                .toList();
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(chunks);

        List<TalentRecommendation> result = service.recommend(posting);

        ArgumentCaptor<SearchRequest> captor = ArgumentCaptor.forClass(SearchRequest.class);
        verify(vectorStore).similaritySearch(captor.capture());
        assertThat(captor.getValue().getFilterExpression().toString()).contains("resumes");
        assertThat(captor.getValue().getTopK()).isEqualTo(30);
        assertThat(result).hasSize(3);
    }
}
