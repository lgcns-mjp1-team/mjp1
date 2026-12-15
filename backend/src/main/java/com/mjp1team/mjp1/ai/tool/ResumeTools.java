package com.mjp1team.mjp1.ai.tool;

import com.mjp1team.mjp1.ai.tool.dto.MyAppliedPosting;
import com.mjp1team.mjp1.ai.tool.dto.MyResumeSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ResumeTools {
    private final CurrentUserProvider currentUserProvider;

    // 가짜 데이터
    private static final Map<Long, List<MyResumeSummary>> RESUME_DB =
            Map.of(
                    1L, List.of(new MyResumeSummary(
                            10L, "백엔드 신입", 0, List.of("Java", "Spring Boot", "MySQL"))),
                    2L, List.of(new MyResumeSummary(
                            20L, "프론트엔드 경력", 3, List.of("React", "TypeScript")))
            );

    private static final Map<Long, List<MyAppliedPosting>> APPLIED_DB =
            Map.of(
                    1L, List.of(
                            new MyAppliedPosting(
                                    100L, "카카오", "백엔드 개발자", "서류합격"),
                            new MyAppliedPosting(
                                    101L, "네이버", "서버 개발자", "지원완료")),
                    2L, List.of(
                            new MyAppliedPosting(
                                    200L, "토스", "프론트엔드 개발자", "지원완료"))
            );

    @Tool(description = "현재 로그인한 사용자 본인의 이력서 요약(희망 직무, 경력 연수, 보유 기술)을 조회한다.")
    public List<MyResumeSummary> getMyResumes() {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] getMyResumes - memberId={}", memberId);
        return RESUME_DB.getOrDefault(memberId, List.of());
    }

    @Tool(description = "현재 로그인한 사용자 본인이 지원한 채용공고 목록과 각 지원 상태를 조회한다.")
    public List<MyAppliedPosting> getMyApplications() {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] getMyApplications - memberId={}", memberId);
        return APPLIED_DB.getOrDefault(memberId, List.of());
    }

    @Tool(description = "공고 ID로 본인이 지원한 공고 1건의 지원 상태를 조회한다. 본인이 지원하지 않은 공고는 조회할 수 없다.")
    public String getMyApplicationStatus(
            @ToolParam(description = "조회할 채용공고 ID. 예: 100") Long postingId) {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] getMyApplicationStatus(postingId={}) - memberId={}", postingId, memberId);

        if (postingId == null) {
            return "공고 ID가 비어 있습니다.";
        }
        // ★ 본인 지원 목록 안에서만 찾는다 → 남의 지원 내역은 구조적으로 조회 불가
        return APPLIED_DB.getOrDefault(memberId, List.of()).stream()
                .filter(a -> a.postingId().equals(postingId))
                .findFirst()
                .map(a -> "%s %s: %s".formatted(a.company(), a.position(), a.status()))
                .orElse("공고 %d번은 본인의 지원 내역에서 찾을 수 없습니다.".formatted(postingId));
    }
}


