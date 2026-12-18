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

    // 조건 검색 결과용: 공고가 없으므로 지원상태는 null, 추천 이유 자리에 이력서 제목
    public static TalentCard from(Resume resume) {
        return new TalentCard(
                resume.getId(),
                resume.getMember().getName(),
                resume.getMember().getEmail(),
                resume.getCareerYears(),
                resume.getDesiredJob(),
                null,
                resume.getTitle());
    }
}
