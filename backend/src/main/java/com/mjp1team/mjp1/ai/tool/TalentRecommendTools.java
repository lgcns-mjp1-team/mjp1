package com.mjp1team.mjp1.ai.tool;

import com.mjp1team.mjp1.ai.rag.TalentRagService;
import com.mjp1team.mjp1.ai.tool.dto.RecommendedTalent;
import com.mjp1team.mjp1.ai.tool.dto.RecruiterPosting;
import com.mjp1team.mjp1.ai.tool.dto.TalentCard;
import com.mjp1team.mjp1.ai.tool.dto.ToolResult;
import com.mjp1team.mjp1.entity.JobPosting;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.ApplicationRepository;
import com.mjp1team.mjp1.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Slf4j
@Component
@RequiredArgsConstructor
public class TalentRecommendTools {

    public static final String FOUND_TALENTS = "foundTalents";
    public static final String USER_MESSAGE = "userMessage";
    static final int MAX_POSTINGS = 20;

    private final CurrentUserProvider currentUserProvider;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final TalentRagService talentRagService;

    @Tool(description = "채용담당자 본인이 등록한 채용공고 목록을 조회한다. "
            + "모집 중(open=true) 공고가 먼저 온다. 인재 추천 대상 공고를 정할 때 사용한다.")
    public ToolResult<RecruiterPosting> getMyJobPostings() {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] getMyJobPostings - memberId={}", memberId);

        if (!currentUserProvider.is(Role.RECRUITER)) {
            return ToolResult.message("채용담당자 전용 기능입니다.");
        }

        List<RecruiterPosting> postings = myPostings(memberId).stream()
                .map(RecruiterPosting::from)
                .toList();

        if (postings.isEmpty()) {
            return ToolResult.message("등록한 채용공고가 없습니다. 공고를 먼저 등록해 주세요.");
        }
        return ToolResult.of(postings);
    }

    @Tool(description = "\"내 공고에 맞는 인재 추천\", \"맞춤 인재 추천\" 요청에 사용한다. "
            + "채용담당자 본인 공고의 요구 기술·직무·경력에 맞는 공개 이력서(인재)를 최대 3명 추천한다. "
            + "각 인재의 추천 이유(recommendationReason)와 이 공고 지원 여부(applied: O 지원함, X 미지원)를 함께 반환한다. "
            + "인재의 이름·이메일은 반환하지 않고 화면의 추천 카드로 따로 표시된다. "
            + "공고는 jobPostingId 또는 postingTitle 중 하나로 지정한다.")
    public ToolResult<RecommendedTalent> recommendTalentsForPosting(
            @ToolParam(description = "본인 채용공고 ID. getMyJobPostings 결과의 jobPostingId 만 사용하고 추측하지 않는다.",
                    required = false) Long jobPostingId,
            @ToolParam(description = "본인 채용공고 제목 또는 제목 일부. 예: 풀스택 웹 개발자",
                    required = false) String postingTitle,
            ToolContext toolContext) {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] recommendTalentsForPosting(jobPostingId={}, postingTitle={}) - memberId={}",
                jobPostingId, postingTitle, memberId);

        if (!currentUserProvider.is(Role.RECRUITER)) {
            return ToolResult.message("채용담당자 전용 기능입니다.");
        }
        if (alreadyRecommended(toolContext)) {
            return ToolResult.message("한 번에 한 공고만 추천할 수 있습니다. 이미 추천한 결과만 안내하고, "
                    + "다른 공고는 사용자가 다시 요청하도록 안내하세요.");
        }

        JobPosting posting = jobPostingId == null ? null : jobPostingRepository.findById(jobPostingId)
                .filter(p -> p.getRecruiter().getId().equals(memberId))
                .orElse(null);

        if (posting == null && postingTitle != null && !postingTitle.isBlank()) {
            List<JobPosting> postings = myPostings(memberId);
            List<JobPosting> matched = findByTitle(postings, postingTitle);
            if (matched.size() != 1) {
                List<JobPosting> candidates = matched.isEmpty() ? postings : matched;
                return ToolResult.message("공고를 하나로 정할 수 없습니다. 다음 본인 공고 중 하나를 골라 제목으로 다시 요청하세요: "
                        + titles(candidates));
            }
            posting = matched.get(0);
        }

        if (posting == null) {
            return ToolResult.message("본인이 등록한 채용공고를 찾지 못했습니다. "
                    + "getMyJobPostings 로 공고를 확인하거나 공고 제목(postingTitle)으로 다시 요청하세요.");
        }

        // 사용자가 공고를 고르지 않았는데 LLM 이 임의로 공고를 정한 경우 되묻는다
        String userMessage = toolContext == null ? null
                : (String) toolContext.getContext().get(USER_MESSAGE);
        if (userMessage != null && !userChosePosting(userMessage, postingTitle, posting)) {
            List<JobPosting> open = myPostings(memberId).stream().filter(JobPosting::isOpen).toList();
            if (open.size() > 1) {
                return ToolResult.message("어느 공고 기준으로 인재를 추천할까요? 공고 제목이나 번호로 말씀해 주세요.\n"
                        + numberedTitles(open));
            }
        }
        Long postingId = posting.getId();

        List<RecommendedTalent> talents = new ArrayList<>();
        List<TalentCard> cards = new ArrayList<>();
        talentRagService.recommend(posting).forEach(recommendation -> {
            Resume resume = recommendation.resume();
            boolean applied = applicationRepository.existsByResumeIdAndJobPostingId(resume.getId(), postingId);
            RecommendedTalent talent = RecommendedTalent.from(recommendation, applied);
            talents.add(talent);
            cards.add(TalentCard.from(talent, resume));
        });

        if (talents.isEmpty()) {
            return ToolResult.message("추천할 수 있는 공개 이력서가 없습니다.");
        }
        collect(toolContext, cards);
        return ToolResult.of(talents);
    }

    @SuppressWarnings("unchecked")
    // 한 요청에서 이미 추천했으면 true (LLM 이 여러 공고를 연달아 추천하는 것을 막는다)
    private static boolean alreadyRecommended(ToolContext toolContext) {
        return toolContext != null
                && toolContext.getContext().get(FOUND_TALENTS) instanceof List<?> list
                && !list.isEmpty();
    }

    private static void collect(ToolContext toolContext, List<TalentCard> cards) {
        if (toolContext == null) {
            return;
        }
        Object found = toolContext.getContext().get(FOUND_TALENTS);
        if (found instanceof List<?> list) {
            ((List<TalentCard>) list).addAll(cards);
        }
    }

    // 최근 공고 최대 MAX_POSTINGS 개, 모집 중인 공고가 먼저 온다
    private List<JobPosting> myPostings(Long memberId) {
        return jobPostingRepository
                .findByRecruiterId(memberId,
                        PageRequest.of(0, MAX_POSTINGS, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .sorted(Comparator.comparing(JobPosting::isOpen).reversed())
                .toList();
    }

    // 제목이 정확히 같으면 그 공고, 아니면 제목을 포함하는 공고들(모집 중 우선)을 반환한다
    static List<JobPosting> findByTitle(List<JobPosting> postings, String title) {
        String query = normalize(title);
        List<JobPosting> exact = postings.stream()
                .filter(p -> normalize(p.getTitle()).equals(query))
                .toList();
        if (!exact.isEmpty()) {
            return exact.subList(0, 1);
        }
        List<JobPosting> contains = postings.stream()
                .filter(p -> normalize(p.getTitle()).contains(query))
                .toList();
        List<JobPosting> open = contains.stream()
                .filter(JobPosting::isOpen)
                .toList();
        return open.isEmpty() ? contains : open;
    }

    // 메시지에 숫자(공고 번호·순번)나 공고 제목의 단어가 있으면 사용자가 공고를 고른 것으로 본다
    static boolean userChosePosting(String userMessage, String postingTitle, JobPosting posting) {
        if (userMessage.matches(".*\\d.*")) {
            return true;
        }
        String message = normalize(userMessage);
        return Stream.of(postingTitle, posting.getTitle())
                .filter(Objects::nonNull)
                .flatMap(title -> Arrays.stream(title.split("[\\s()\\[\\]+·,/]+")))
                .filter(word -> word.length() >= 2)
                .anyMatch(word -> message.contains(normalize(word)));
    }

    private static String numberedTitles(List<JobPosting> postings) {
        return IntStream.range(0, postings.size())
                .mapToObj(i -> (i + 1) + ". " + postings.get(i).getTitle() + " - 최소 경력: "
                        + postings.get(i).getMinCareerYears() + "년")
                .collect(Collectors.joining("\n"));
    }

    private static String normalize(String text) {
        return text == null ? "" : text.replaceAll("\\s+", "").toLowerCase();
    }

    private static String titles(List<JobPosting> postings) {
        return postings.stream().map(JobPosting::getTitle).toList().toString();
    }

}
