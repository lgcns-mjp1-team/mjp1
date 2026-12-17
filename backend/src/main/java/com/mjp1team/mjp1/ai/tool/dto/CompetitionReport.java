package com.mjp1team.mjp1.ai.tool.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

// 통계를 줄 수 없는 경우 해당 필드는 null 로 두고 JSON 에서 빼서, LLM 이 0·빈 목록을 사실처럼 말하지 않게 한다
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CompetitionReport(
        Long postingId,
        Integer totalApplicantCount,  // 이 공고의 전체 지원자 수 (본인 포함)
        Boolean appliedByMe,          // 본인이 이미 지원했는지
        Integer otherApplicantCount,  // 통계에 쓴 본인 제외 지원자 수
        Double avgCareerYears,
        List<SkillStat> topSkills,
        List<String> mySkillMissing,
        List<CertificateStat> topCertificates,
        List<String> myCertificateMissing,
        String message
) {
    public static CompetitionReport unavailable(String message) {
        return new CompetitionReport(null, null, null, null, null, null, null, null, null, message);
    }

    // 인원은 알려 주되 통계(평균 경력, 보유 기술·자격증, 부족한 기술·자격증)는 숨긴다
    public static CompetitionReport statsHidden(Long postingId, int totalApplicantCount, boolean appliedByMe,
                                                int otherApplicantCount, String message) {
        return new CompetitionReport(postingId, totalApplicantCount, appliedByMe, otherApplicantCount,
                null, null, null, null, null, message);
    }
}
