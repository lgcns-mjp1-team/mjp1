package com.mjp1team.mjp1.ai.tool;

import com.mjp1team.mjp1.ai.tool.dto.TalentCard;
import com.mjp1team.mjp1.ai.tool.dto.ToolResult;
import com.mjp1team.mjp1.ai.tool.dto.TalentSummary;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.ResumeSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

// 채용담당자용 인재(공개 이력서) 검색 Tool
@Slf4j
@Component
@RequiredArgsConstructor
public class  TalentSearchTools {

    // LLM 에 넘기는 양 제한 (토큰 비용, 개인정보 노출 범위)
    private static final int MAX_RESULTS = 3;

    private final CurrentUserProvider currentUserProvider;
    private final ResumeSearchRepository resumeSearchRepository;

    @Tool(description = "채용담당자가 공개된 구직자 이력서(인재)를 조건으로 검색한다. "
            + "보유 기술, 최소 경력 연수, 이력서 제목 키워드로 검색할 수 있고 조건은 모두 선택이다. "
            + "비공개 이력서와 연락처·실명 등 개인정보는 제공하지 않는다. "
            + "사용자가 기술·경력 조건을 직접 말한 검색에만 사용하고, 채용공고 기준 인재 추천에는 사용하지 않는다.")
    public ToolResult<TalentSummary> searchTalents(
            @ToolParam(description = "보유 기술 1개. 예: Java, React. 백엔드·프론트엔드 같은 직무는 keyword 에 넣는다", required = false) String skill,
            @ToolParam(description = "최소 경력 연수. 예: 2", required = false) Integer minCareerYears,
            @ToolParam(description = "직무나 이력서 제목 키워드. 예: 백엔드, 프론트엔드, 데이터", required = false) String keyword,
            ToolContext toolContext) {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] searchTalents(skill={}, minCareerYears={}, keyword={}) - memberId={}",
                skill, minCareerYears, keyword, memberId);

        // 2차 방어: Tool 등록이 잘못돼도 채용담당자가 아니면 검색 불가
        if (!currentUserProvider.is(Role.RECRUITER)) {
            log.info("[Tool 거절] searchTalents - 채용담당자 아님, memberId={}", memberId);
            return ToolResult.message("인재 검색은 채용담당자만 사용할 수 있습니다.");
        }

        // 검색 기능의 쿼리를 재사용: 공개(isPublic=true) 이력서만 조회한다
        Page<Resume> page = search(keyword, skill, minCareerYears);

        // LLM 이 "백엔드" 같은 직무를 기술(skill)로 넣은 경우 제목 키워드로 한 번 더 찾는다
        if (page.isEmpty() && blankToNull(skill) != null && blankToNull(keyword) == null) {
            page = search(skill, null, minCareerYears);
        }

        if (page.isEmpty()) {
            return ToolResult.message("조건에 맞는 공개 이력서가 없습니다.");
        }
        TalentRecommendTools.collect(toolContext, page.map(TalentCard::from).getContent());
        return ToolResult.of(
                page.getTotalElements(),
                page.map(TalentSummary::from).getContent());
    }

    private Page<Resume> search(String keyword, String skill, Integer minCareerYears) {
        return resumeSearchRepository.searchPublicResumes(
                blankToNull(keyword),
                blankToNull(skill),
                minCareerYears,
                PageRequest.of(0, MAX_RESULTS, Sort.by(Sort.Direction.DESC, "careerYears")));
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
