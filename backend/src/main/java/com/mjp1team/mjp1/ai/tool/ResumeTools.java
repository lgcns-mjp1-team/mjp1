package com.mjp1team.mjp1.ai.tool;

import com.mjp1team.mjp1.ai.tool.dto.CompetitionReport;
import com.mjp1team.mjp1.ai.tool.dto.MyAppliedPosting;
import com.mjp1team.mjp1.ai.tool.dto.MyResumeSummary;
import com.mjp1team.mjp1.ai.tool.dto.SkillStat;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ResumeTools {
    private final CurrentUserProvider currentUserProvider;
    private final ResumeRepository resumeRepository;
    // 가짜 데이터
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

    private static final int MIN_OTHER_APPLICANTS = 3;

    private record ApplicantProfile(Long memberId, int careerYears, List<String> skills) {}

    private static final Map<Long, List<ApplicantProfile>> APPLICANTS_DB = Map.of(
            100L, List.of(
                    new ApplicantProfile(1L, 0, List.of("Java", "Spring Boot", "MySQL")),
                    new ApplicantProfile(3L, 2, List.of("Java", "Spring Boot", "Docker", "AWS")),
                    new ApplicantProfile(4L, 1, List.of("Java", "JPA", "Docker")),
                    new ApplicantProfile(5L, 3, List.of("Kotlin", "Spring Boot", "AWS", "Redis")),
                    new ApplicantProfile(6L, 0, List.of("Java", "Spring Boot", "Docker"))),
            101L, List.of(
                    new ApplicantProfile(1L, 0, List.of("Java", "Spring Boot", "MySQL")),
                    new ApplicantProfile(7L, 5, List.of("Java", "Kafka")))
    );


    @Tool(description = "현재 로그인한 사용자 본인의 이력서 요약(이력서 제목, 신입/경력, 희망 직무, 경력 연수, 보유 기술)을 조회한다.")
    public MyResumeSummary getMyResume() {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] getMyResume - memberId={}", memberId);
        if (!currentUserProvider.is(Role.SEEKER)) {
            log.info("[Tool 거절] getMyResume - 구직자 아님, memberId={}", memberId);
            return MyResumeSummary.denied("내 이력서 조회는 구직자만 사용할 수 있습니다.");
        }
        return resumeRepository.findByMemberId(memberId)
                .map(MyResumeSummary::from)
                .orElseGet(MyResumeSummary::notFound);
    }

    @Tool(description = "현재 로그인한 사용자 본인이 지원한 채용공고 목록과 각 지원 상태를 조회한다.")
    public List<MyAppliedPosting> getMyApplications() {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] getMyApplications - memberId={}", memberId);
        if (!currentUserProvider.is(Role.SEEKER)) {
            log.info("[Tool 거절] getMyApplications - 구직자 아님, memberId={}", memberId);
            return List.of();
        }
        return APPLIED_DB.getOrDefault(memberId, List.of());
    }

    @Tool(description = "공고 ID로 본인이 지원한 공고 1건의 지원 상태를 조회한다. 본인이 지원하지 않은 공고는 조회할 수 없다.")
    public String getMyApplicationStatus(
            @ToolParam(description = "조회할 채용공고 ID. 예: 100") Long postingId) {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] getMyApplicationStatus(postingId={}) - memberId={}", postingId, memberId);
        if (!currentUserProvider.is(Role.SEEKER)) {
            log.info("[Tool 거절] getMyApplicationStatus - 구직자 아님, memberId={}", memberId);
            return "지원 조회는 구직자만 사용할 수 있습니다.";
        }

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

    @Tool(description = "본인이 지원한 채용공고의 경쟁 현황을 익명 통계로 분석한다. " +
            "다른 지원자 수, 평균 경력, 지원자들이 많이 보유한 기술과 비율, 본인에게 부족한 기술을 반환한다. " +
            "개별 지원자의 이름이나 이력서 원문은 제공하지 않는다.")
    public CompetitionReport analyzeCompetition(
            @ToolParam(description = "분석할 채용공고 ID. 예: 100") Long postingId) {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] analyzeCompetition(postingId={}) - memberId={}", postingId, memberId);
        if (!currentUserProvider.is(Role.SEEKER)) {
            log.info("[Tool 거절] analyzeCompetition - 구직자 아님, memberId={}", memberId);
            return CompetitionReport.unavailable("경쟁 분석은 구직자만 사용할 수 있습니다.");
        }

        if (postingId == null) {
            return CompetitionReport.unavailable("공고 ID가 비어 있습니다.");
        }

        // 본인이 지원한 공고인지 검증
        boolean applied = APPLIED_DB.getOrDefault(memberId, List.of()).stream()
                .anyMatch(a -> a.postingId().equals(postingId));
        if (!applied) {
            return CompetitionReport.unavailable("본인이 지원한 공고만 분석할 수 있습니다.");
        }

        // 나를 뺀 지원자
        List<ApplicantProfile> others = APPLICANTS_DB.getOrDefault(postingId, List.of()).stream()
                .filter(p -> !p.memberId().equals(memberId))
                .toList();

        // 인원이 적으면 특정인 추정 위험 → 통계 제공 안 함
        if (others.size() < MIN_OTHER_APPLICANTS) {
            return CompetitionReport.unavailable(
                    "다른 지원자가 %d명 미만이라 통계를 제공하지 않습니다.".formatted(MIN_OTHER_APPLICANTS));
        }

        // 집계: 평균 경력
        double avgCareer = others.stream().mapToInt(ApplicantProfile::careerYears).average().orElse(0);

        // 집계: 기술별 보유 비율 Top 5
        Map<String, Long> skillCounts = others.stream()
                .flatMap(p -> p.skills().stream())
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));
        List<SkillStat> topSkills = skillCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new SkillStat(e.getKey(), (int) Math.round(e.getValue() * 100.0 / others.size())))
                .toList();

        // 내 이력서와 비교
        List<String> mySkills = resumeRepository.findByMemberId(memberId)
                .map(MyResumeSummary::from)
                .map(MyResumeSummary::skills)
                .orElse(List.of());
        List<String> missing = topSkills.stream()
                .map(SkillStat::skill)
                .filter(s -> !mySkills.contains(s))
                .toList();

        return new CompetitionReport(postingId, others.size(),
                Math.round(avgCareer * 10) / 10.0, topSkills, missing, null);
    }

}


