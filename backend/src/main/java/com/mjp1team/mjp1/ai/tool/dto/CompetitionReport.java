package com.mjp1team.mjp1.ai.tool.dto;

import java.util.List;

public record CompetitionReport(
        Long postingId,
        int totalApplicantCount,      // 이 공고의 전체 지원자 수 (본인 포함)
        boolean appliedByMe,          // 본인이 이미 지원했는지
        int otherApplicantCount,      // 통계에 쓴 본인 제외 지원자 수
        double avgCareerYears,
        List<SkillStat> topSkills,
        List<String> mySkillMissing,
        String message
) {
    public static CompetitionReport unavailable(String message) {
        return new CompetitionReport(
                null, 0, false, 0, 0, List.of(), List.of(), message);
    }
}
