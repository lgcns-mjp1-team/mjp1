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
import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TalentRecommendTools {

    public static final String FOUND_TALENTS = "foundTalents";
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

        List<RecruiterPosting> postings = jobPostingRepository
                .findByRecruiterId(memberId,
                        PageRequest.of(0, MAX_POSTINGS, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(RecruiterPosting::from)
                .stream()
                .sorted(Comparator.comparing(RecruiterPosting::open).reversed())
                .toList();

        if (postings.isEmpty()) {
            return ToolResult.message("등록한 채용공고가 없습니다. 공고를 먼저 등록해 주세요.");
        }
        return ToolResult.of(postings);
    }

    @Tool(description = "채용담당자 본인 공고의 요구 기술·직무·경력에 맞는 공개 이력서(인재)를 최대 3명 추천한다. "
            + "각 인재의 추천 이유(recommendationReason)와 이 공고 지원 여부(applied: O 지원함, X 미지원)를 함께 반환한다. "
            + "인재의 이름·이메일은 반환하지 않고 화면의 추천 카드로 따로 표시된다.")
    public ToolResult<RecommendedTalent> recommendTalentsForPosting(
            @ToolParam(description = "인재를 추천받을 본인 채용공고 ID") Long jobPostingId,
            ToolContext toolContext) {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] recommendTalentsForPosting(jobPostingId={}) - memberId={}", jobPostingId, memberId);

        if (!currentUserProvider.is(Role.RECRUITER)) {
            return ToolResult.message("채용담당자 전용 기능입니다.");
        }
        if (jobPostingId == null) {
            return ToolResult.message("인재를 추천받을 채용공고를 먼저 선택해 주세요.");
        }

        JobPosting posting = jobPostingRepository.findById(jobPostingId).orElse(null);
        if (posting == null || !posting.getRecruiter().getId().equals(memberId)) {
            return ToolResult.message("본인이 등록한 채용공고만 인재를 추천받을 수 있습니다.");
        }

        List<RecommendedTalent> talents = new ArrayList<>();
        List<TalentCard> cards = new ArrayList<>();
        talentRagService.recommend(posting).forEach(recommendation -> {
            Resume resume = recommendation.resume();
            boolean applied = applicationRepository.existsByResumeIdAndJobPostingId(resume.getId(), jobPostingId);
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
    private static void collect(ToolContext toolContext, List<TalentCard> cards) {
        if (toolContext == null) {
            return;
        }
        Object found = toolContext.getContext().get(FOUND_TALENTS);
        if (found instanceof List<?> list) {
            ((List<TalentCard>) list).addAll(cards);
        }
    }
}
