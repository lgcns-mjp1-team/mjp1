package com.mjp1team.mjp1.ai.tool;

import com.mjp1team.mjp1.ai.rag.JobRagService;
import com.mjp1team.mjp1.ai.rag.dto.JobRecommendationResponse;
import com.mjp1team.mjp1.ai.tool.dto.JobPostingSummary;
import com.mjp1team.mjp1.ai.tool.dto.JobSearchResult;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import com.mjp1team.mjp1.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobSearchTools {

    public static final String FOUND_POSTINGS = "foundPostings";

    private static final int SEARCH_CANDIDATES = 20;
    private static final int MAX_RESULTS = 5;

    private final CurrentUserProvider currentUserProvider;
    private final JobRagService jobRagService;
    private final JobPostingRepository jobPostingRepository;
    private final ResumeRepository resumeRepository;

    @Tool(description = "채용공고를 자연어 조건으로 검색한다. 직무, 기술, 회사, 지역, 경력 등 공고를 찾는 질문에 사용한다. "
            + "모집 중인 공고만 최대 5개 반환한다. 결과가 없으면 message 를 전한다.")
    public JobSearchResult searchJobPostings(
            @ToolParam(description = "검색할 내용. 예: 백엔드 Java Spring 개발자") String query,
            @ToolParam(description = "근무 지역. 서울, 경기, 인천, 부산, 원격, 기타 지역 중 하나. 사용자가 지역을 말하지 않았으면 비운다",
                    required = false) String location,
            @ToolParam(description = "직무 카테고리. 백엔드, 프론트엔드, 풀스택, 데이터, AI, 기타 중 하나. 확실하지 않으면 비운다",
                    required = false) String jobCategory,
            @ToolParam(description = "지원자가 충족해야 하는 최대 최소경력 연수. 신입 공고만 찾으면 0, 경력 3년이면 3. 말하지 않았으면 비운다",
                    required = false) Integer maxCareerYears,
            ToolContext toolContext) {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] searchJobPostings(query={}, location={}, jobCategory={}, maxCareerYears={}) - memberId={}",
                query, location, jobCategory, maxCareerYears, memberId);
        if (!currentUserProvider.is(Role.SEEKER)) {
            log.info("[Tool 거절] searchJobPostings - 구직자 아님, memberId={}", memberId);
            return JobSearchResult.message("채용공고 검색은 구직자만 사용할 수 있습니다.");
        }
        if (query == null || query.isBlank()) {
            return JobSearchResult.message("검색할 내용이 비어 있습니다.");
        }

        List<Document> documents = jobRagService.search(
                query.trim(), SEARCH_CANDIDATES, blankToNull(location), blankToNull(jobCategory));

        List<JobPostingSummary> postings = toOpenPostings(documents).stream()
                .filter(p -> maxCareerYears == null || p.getMinCareerYears() <= maxCareerYears)
                .limit(MAX_RESULTS)
                .map(JobPostingSummary::from)
                .toList();

        if (postings.isEmpty()) {
            return JobSearchResult.message("조건에 맞는 모집 중인 채용공고가 없습니다.");
        }
        collect(toolContext, postings);
        return JobSearchResult.of(postings);
    }

    @Tool(description = "현재 로그인한 구직자의 이력서(희망 직무, 보유 기술, 경력, 희망 지역)에 맞는 모집 중인 채용공고를 최대 4개 추천한다. "
            + "각 공고에 추천 이유가 포함된다. 결과가 없거나 이력서가 없으면 message 를 전한다.")
    public JobSearchResult recommendJobsForMe(ToolContext toolContext) {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] recommendJobsForMe - memberId={}", memberId);
        if (!currentUserProvider.is(Role.SEEKER)) {
            log.info("[Tool 거절] recommendJobsForMe - 구직자 아님, memberId={}", memberId);
            return JobSearchResult.message("공고 추천은 구직자만 사용할 수 있습니다.");
        }
        if (!resumeRepository.existsByMemberId(memberId)) {
            return JobSearchResult.message("등록된 이력서가 없습니다. 이력서를 등록하면 맞춤 공고를 추천받을 수 있어요.");
        }

        List<JobPostingSummary> postings = jobRagService.recommend(memberId).stream()
                .map(JobSearchTools::toSummary)
                .toList();

        if (postings.isEmpty()) {
            return JobSearchResult.message("추천할 수 있는 모집 중인 채용공고가 없습니다.");
        }
        collect(toolContext, postings);
        return JobSearchResult.of(postings);
    }

    private List<JobPosting> toOpenPostings(List<Document> documents) {
        Set<Long> ids = new LinkedHashSet<>();
        for (Document document : documents) {
            Object id = document.getMetadata().get("jobPostingId");
            if (id != null) {
                ids.add(Long.valueOf(id.toString()));
            }
        }
        Map<Long, JobPosting> byId = jobPostingRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(JobPosting::getId, Function.identity()));
        return ids.stream()
                .map(byId::get)
                .filter(p -> p != null && p.isOpen())
                .toList();
    }

    private static JobPostingSummary toSummary(JobRecommendationResponse r) {
        return new JobPostingSummary(r.jobPostingId(), r.companyName(), r.title(), r.jobCategory(),
                r.requiredSkills(), r.minCareerYears(), r.location(), r.deadline(), r.recommendationReason());
    }

    @SuppressWarnings("unchecked")
    private static void collect(ToolContext toolContext, List<JobPostingSummary> postings) {
        if (toolContext == null) {
            return;
        }
        Object found = toolContext.getContext().get(FOUND_POSTINGS);
        if (found instanceof List<?> list) {
            ((List<JobPostingSummary>) list).addAll(postings);
        }
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
