package com.mjp1team.mjp1.ai.tool.dto;

import com.mjp1team.mjp1.entity.Resume;

// 채용담당자 화면에 표시할 추천 인재 카드 (LLM 에는 넘기지 않는다)
public record TalentCard(
        Long resumeId,
        String name,
        String email,
        int careerYears,
        String desiredJob,
        String applied,
        String recommendationReason
) {
    public static TalentCard from(RecommendedTalent talent, Resume resume) {
        return new TalentCard(
                talent.resumeId(),
                resume.getMember().getName(),
                resume.getMember().getEmail(),
                talent.careerYears(),
                talent.desiredJob(),
                talent.applied(),
                talent.recommendationReason());
    }
}
