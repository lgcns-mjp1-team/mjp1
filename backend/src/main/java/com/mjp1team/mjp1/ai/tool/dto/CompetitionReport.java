package com.mjp1team.mjp1.ai.tool.dto;

import java.util.List;

public record CompetitionReport(
        Long postingId,
        int otherApplicantCount,
        double avgCareerYears,
        List<SkillStat> topSkills,
        List<String> mySkillMissing,
        String message
) {
    public static CompetitionReport unavailable(String message) {
        return new CompetitionReport(
                null, 0,0,List.of(),List.of(), message);
    }
}
