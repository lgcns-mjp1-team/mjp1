package com.mjp1team.mjp1.ai.tool.dto;

import com.mjp1team.mjp1.ai.rag.dto.TalentRecommendation;
import com.mjp1team.mjp1.entity.Certificate;
import com.mjp1team.mjp1.entity.Resume;

import java.util.List;

// LLM 에 넘기는 추천 인재 정보. 실명·이메일은 넣지 않고 TalentCard 로 화면에만 보낸다
public record RecommendedTalent(
        Long resumeId,
        String title,
        String desiredJob,
        int careerYears,
        List<String> skills,
        List<String> certificates,
        String desiredLocation,
        String applied,
        String recommendationReason
) {
    public static RecommendedTalent from(TalentRecommendation recommendation, boolean applied) {
        Resume r = recommendation.resume();
        return new RecommendedTalent(
                r.getId(),
                r.getTitle(),
                r.getDesiredJob(),
                r.getCareerYears() == null ? 0 : r.getCareerYears(),
                TalentSummary.splitSkills(r.getSkills()),
                r.getCertificates().stream().map(Certificate::getName).toList(),
                r.getDesiredLocation(),
                applied ? "O" : "X",
                recommendation.recommendationReason());
    }
}
