package com.mjp1team.mjp1.ai.rag.dto;

import java.time.LocalDate;

public record JobRecommendationResponse(
        Long jobPostingId,
        String companyName,
        String title,
        String jobCategory,
        String requiredSkills,
        Integer minCareerYears,
        String location,
        LocalDate deadline,
        Double similarityScore,
        String recommendationReason
) {
}