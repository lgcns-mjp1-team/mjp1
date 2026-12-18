package com.mjp1team.mjp1.tool;

import com.mjp1team.mjp1.ai.rag.JobRagService;
import com.mjp1team.mjp1.ai.rag.dto.JobRecommendationResponse;
import com.mjp1team.mjp1.ai.tool.CurrentUserProvider;
import com.mjp1team.mjp1.ai.tool.JobSearchTools;
import com.mjp1team.mjp1.ai.tool.dto.JobPostingSummary;
import com.mjp1team.mjp1.ai.tool.dto.ToolResult;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import com.mjp1team.mjp1.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.document.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JobSearchToolsTest {

    private static final Long ME = 1L;

    @Mock CurrentUserProvider currentUserProvider;
    @Mock JobRagService jobRagService;
    @Mock JobPostingRepository jobPostingRepository;
    @Mock ResumeRepository resumeRepository;

    @InjectMocks JobSearchTools jobSearchTools;

    private List<JobPostingSummary> found;
    private ToolContext toolContext;

    @BeforeEach
    void loginAsSeeker() {
        when(currentUserProvider.currentMemberId()).thenReturn(ME);
        when(currentUserProvider.is(Role.SEEKER)).thenReturn(true);
        found = new ArrayList<>();
        toolContext = new ToolContext(Map.of(JobSearchTools.FOUND_POSTINGS, found));
    }

    private void loginAsRecruiter() {
        when(currentUserProvider.is(Role.SEEKER)).thenReturn(false);
        when(currentUserProvider.is(Role.RECRUITER)).thenReturn(true);
    }

    private static Document chunk(Long postingId) {
        return new Document("공고 " + postingId, Map.of("collection", "jobs", "jobPostingId", postingId.toString()));
    }

    private static JobPosting posting(Long id, int minCareerYears, boolean open) {
        JobPosting posting = mock(JobPosting.class);
        when(posting.getId()).thenReturn(id);
        when(posting.getCompanyName()).thenReturn("회사" + id);
        when(posting.getTitle()).thenReturn("백엔드 개발자 " + id);
        when(posting.getJobCategory()).thenReturn("백엔드");
        when(posting.getRequiredSkills()).thenReturn("Java, Spring");
        when(posting.getMinCareerYears()).thenReturn(minCareerYears);
        when(posting.getLocation()).thenReturn("서울");
        when(posting.getDeadline()).thenReturn(LocalDate.of(2027, 1, 31));
        when(posting.isOpen()).thenReturn(open);
        return posting;
    }

    @Nested
    @DisplayName("searchJobPostings - 공고 검색")
    class SearchJobPostings {

        @Test
        @DisplayName("벡터 검색 순서를 유지하고, 마감 공고와 같은 공고의 중복 청크는 뺀다")
        void filtersClosedAndDuplicates() {
            when(jobRagService.search(anyString(), anyInt(), any(), any()))
                    .thenReturn(List.of(chunk(3L), chunk(1L), chunk(3L), chunk(2L)));
            List<JobPosting> postings = List.of(posting(1L, 0, true), posting(2L, 0, false), posting(3L, 0, true));
            when(jobPostingRepository.findAllById(any())).thenReturn(postings);

            ToolResult<JobPostingSummary> result = jobSearchTools.searchJobPostings("백엔드", null, null, null, toolContext);

            assertThat(result.message()).isNull();
            assertThat(result.items()).extracting(JobPostingSummary::jobPostingId).containsExactly(3L, 1L);
            assertThat(found).extracting(JobPostingSummary::jobPostingId).containsExactly(3L, 1L);
        }

        @Test
        @DisplayName("maxCareerYears 가 있으면 최소 경력이 그 이하인 공고만 남긴다")
        void filtersByCareer() {
            when(jobRagService.search(anyString(), anyInt(), any(), any()))
                    .thenReturn(List.of(chunk(1L), chunk(2L)));
            List<JobPosting> postings = List.of(posting(1L, 3, true), posting(2L, 0, true));
            when(jobPostingRepository.findAllById(any())).thenReturn(postings);

            ToolResult<JobPostingSummary> result = jobSearchTools.searchJobPostings("백엔드 신입", null, null, 0, toolContext);

            assertThat(result.items()).extracting(JobPostingSummary::jobPostingId).containsExactly(2L);
        }

        @Test
        @DisplayName("빈 지역·직무는 필터 없이(null) 검색한다")
        void blankFiltersAreNull() {
            when(jobRagService.search(anyString(), anyInt(), any(), any())).thenReturn(List.of());

            jobSearchTools.searchJobPostings("백엔드", " ", "", null, toolContext);

            verify(jobRagService).search(eq("백엔드"), anyInt(), isNull(), isNull());
        }

        @Test
        @DisplayName("결과가 없으면 message 를 주고 jobPostings 에 담지 않는다")
        void noResult() {
            when(jobRagService.search(anyString(), anyInt(), any(), any())).thenReturn(List.of());

            ToolResult<JobPostingSummary> result = jobSearchTools.searchJobPostings("없는 직무", "부산", null, null, toolContext);

            assertThat(result.items()).isEmpty();
            assertThat(result.message()).isNotBlank();
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("채용담당자는 검색할 수 없다")
        void recruiterDenied() {
            loginAsRecruiter();

            ToolResult<JobPostingSummary> result = jobSearchTools.searchJobPostings("백엔드", null, null, null, toolContext);

            assertThat(result.items()).isEmpty();
            assertThat(result.message()).contains("구직자만");
            verifyNoInteractions(jobRagService);
        }
    }

    @Nested
    @DisplayName("recommendJobsForMe - 맞춤 추천")
    class RecommendJobsForMe {

        @Test
        @DisplayName("본인 회원 ID 로 추천하고 추천 이유를 함께 준다")
        void recommendsForMe() {
            when(resumeRepository.existsByMemberId(ME)).thenReturn(true);
            when(jobRagService.recommend(ME)).thenReturn(List.of(new JobRecommendationResponse(
                    7L, "회사7", "백엔드 개발자", "백엔드", "Java", 0, "서울", LocalDate.of(2027, 1, 31), "Java 경험이 맞습니다.")));

            ToolResult<JobPostingSummary> result = jobSearchTools.recommendJobsForMe(toolContext);

            assertThat(result.items()).singleElement()
                    .satisfies(p -> {
                        assertThat(p.jobPostingId()).isEqualTo(7L);
                        assertThat(p.recommendationReason()).isEqualTo("Java 경험이 맞습니다.");
                    });
            assertThat(found).hasSize(1);
        }

        @Test
        @DisplayName("이력서가 없으면 추천을 호출하지 않고 안내한다")
        void noResume() {
            when(resumeRepository.existsByMemberId(ME)).thenReturn(false);

            ToolResult<JobPostingSummary> result = jobSearchTools.recommendJobsForMe(toolContext);

            assertThat(result.message()).contains("이력서");
            verifyNoInteractions(jobRagService);
        }

        @Test
        @DisplayName("채용담당자는 추천받을 수 없다")
        void recruiterDenied() {
            loginAsRecruiter();

            ToolResult<JobPostingSummary> result = jobSearchTools.recommendJobsForMe(toolContext);

            assertThat(result.message()).contains("구직자만");
            verifyNoInteractions(jobRagService);
            verify(resumeRepository, org.mockito.Mockito.never()).existsByMemberId(anyLong());
        }
    }
}
