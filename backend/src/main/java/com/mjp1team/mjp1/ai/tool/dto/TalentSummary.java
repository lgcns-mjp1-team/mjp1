package com.mjp1team.mjp1.ai.tool.dto;

import com.mjp1team.mjp1.entity.Resume;

import java.util.Arrays;
import java.util.List;

// 채용담당자에게 보여 주는 인재 요약
// 이메일, 자기소개서, 희망 연봉, 포트폴리오 URL 은 넣지 않는다 (반환 데이터 최소화)
public record TalentSummary(
        Long resumeId,
        String maskedName,   // 김** (실명 노출 방지)
        String title,
        String desiredJob,
        int careerYears,
        List<String> skills
) {
    public static TalentSummary from(Resume r) {
        return new TalentSummary(
                r.getId(),
                mask(r.getMember().getName()),
                r.getTitle(),
                r.getDesiredJob(),
                r.getCareerYears(),
                splitSkills(r.getSkills()));
    }

    // "김영섭" → "김**"
    private static String mask(String name) {
        if (name == null || name.isBlank()) {
            return "익명";
        }
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }

    // "Java, Spring Boot" → ["Java", "Spring Boot"]
    private static List<String> splitSkills(String skills) {
        if (skills == null || skills.isBlank()) {
            return List.of();
        }
        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
