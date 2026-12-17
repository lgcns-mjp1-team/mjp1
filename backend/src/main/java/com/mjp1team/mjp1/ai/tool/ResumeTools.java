package com.mjp1team.mjp1.ai.tool;

import com.mjp1team.mjp1.ai.tool.dto.CertificateStat;
import com.mjp1team.mjp1.ai.tool.dto.CompetitionReport;
import com.mjp1team.mjp1.ai.tool.dto.MyAppliedPosting;
import com.mjp1team.mjp1.ai.tool.dto.MyApplications;
import com.mjp1team.mjp1.ai.tool.dto.OwnerNotice;
import com.mjp1team.mjp1.ai.tool.dto.MyResumeSummary;
import com.mjp1team.mjp1.ai.tool.dto.SkillStat;
import com.mjp1team.mjp1.entity.Certificate;
import com.mjp1team.mjp1.entity.Resume;
import com.mjp1team.mjp1.entity.Role;
import com.mjp1team.mjp1.repository.ApplicationRepository;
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
    private final ApplicationRepository applicationRepository;
    private static final int MIN_OTHER_APPLICANTS = 3;

    private record ApplicantProfile(Long memberId, int careerYears, List<String> skills, List<String> certificates) {}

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
    public MyApplications getMyApplications() {
        Long memberId = currentUserProvider.currentMemberId();
        log.info("[Tool 호출] getMyApplications - memberId={}", memberId);
        if (!currentUserProvider.is(Role.SEEKER)) {
            log.info("[Tool 거절] getMyApplications - 구직자 아님, memberId={}", memberId);
            return MyApplications.denied();
        }
        return MyApplications.of(findMyApplied(memberId));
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
        return findMyApplied(memberId).stream()
                .filter(a -> a.postingId().equals(postingId))
                .findFirst()
                .map(a -> "%s\n%s %s: %s".formatted(OwnerNotice.TEXT, a.company(), a.position(), a.status()))
                .orElse("공고 %d번은 본인의 지원 내역에서 찾을 수 없습니다.".formatted(postingId));
    }

    @Tool(description = "채용공고의 경쟁 현황을 익명 통계로 분석한다. 지원하기 전인 공고도 분석할 수 있다. " +
            "전체 지원자 수(본인 포함), 본인 지원 여부, 본인을 제외한 다른 지원자 수, " +
            "다른 지원자들의 평균 경력, 많이 보유한 기술과 비율, 본인에게 부족한 기술, " +
            "많이 보유한 자격증과 비율, 본인에게 없는 자격증을 반환한다. " +
            "통계는 본인을 제외한 다른 지원자 기준이므로, 답할 때 전체 지원자 수와 통계 기준 인원을 구분해서 말한다. " +
            "message 가 있으면 평균 경력·보유 기술·자격증 통계는 말하지 말고 message 내용을 전하되, " +
            "전체 지원자 수와 본인 지원 여부는 함께 알려 준다. " +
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

        // 지원 여부와 관계없이 분석 가능. 나를 뺀 지원자 (지원 전이면 전체 지원자)
        List<ApplicantProfile> applicants = findApplicants(postingId);
        boolean appliedByMe = applicants.stream().anyMatch(p -> p.memberId().equals(memberId));
        List<ApplicantProfile> others = applicants.stream()
                .filter(p -> !p.memberId().equals(memberId))
                .toList();

        // 인원이 적으면 특정인 추정 위험 → 통계만 빼고, 인원 수·본인 지원 여부는 실제 값으로 알려준다
        // (통계 필드를 0·빈 목록으로 채우면 LLM이 "평균 경력 0년, 부족한 기술 없음"으로 잘못 답한다)
        if (others.size() < MIN_OTHER_APPLICANTS) {
            return CompetitionReport.statsHidden(postingId, applicants.size(), appliedByMe, others.size(),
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

        // 집계: 자격증별 보유 비율 Top 5 (한 사람이 같은 자격증을 여러 줄 적어도 1번만 센다)
        Map<String, Long> certificateCounts = others.stream()
                .flatMap(p -> p.certificates().stream().distinct())
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));
        List<CertificateStat> topCertificates = certificateCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> new CertificateStat(e.getKey(), (int) Math.round(e.getValue() * 100.0 / others.size())))
                .toList();

        // 내 이력서와 비교
        Resume myResume = resumeRepository.findByMemberId(memberId).orElse(null);
        List<String> mySkills = myResume == null ? List.of() : MyResumeSummary.from(myResume).skills();
        List<String> myCertificates = myResume == null ? List.of() : certificateNames(myResume);
        List<String> missing = topSkills.stream()
                .map(SkillStat::skill)
                .filter(s -> !mySkills.contains(s))
                .toList();
        List<String> missingCertificates = topCertificates.stream()
                .map(CertificateStat::certificate)
                .filter(c -> !myCertificates.contains(c))
                .toList();

        return new CompetitionReport(postingId, applicants.size(), appliedByMe, others.size(),
                Math.round(avgCareer * 10) / 10.0, topSkills, missing,
                topCertificates, missingCertificates, null);
    }

    private List<MyAppliedPosting> findMyApplied(Long memberId) {
        return applicationRepository.findMyApplications(memberId).stream()
                .map(MyAppliedPosting::from)
                .toList();
    }

    private List<ApplicantProfile> findApplicants(Long postingId) {
        return applicationRepository.findApplicantsWithResume(postingId).stream()
                .map(a -> new ApplicantProfile(
                        a.getResume().getMember().getId(),
                        a.getResume().getCareerYears(),
                        MyResumeSummary.from(a.getResume()).skills(),
                        certificateNames(a.getResume())))
                .toList();
    }

    private static List<String> certificateNames(Resume resume) {
        if (resume.getCertificates() == null) {
            return List.of();
        }
        return resume.getCertificates().stream()
                .map(Certificate::getName)
                .filter(n -> n != null && !n.isBlank())
                .map(String::trim)
                .toList();
    }

}


