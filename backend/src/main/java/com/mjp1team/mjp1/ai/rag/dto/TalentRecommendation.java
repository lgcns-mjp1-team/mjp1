package com.mjp1team.mjp1.ai.rag.dto;

import com.mjp1team.mjp1.entity.Resume;

public record TalentRecommendation(Resume resume, String recommendationReason) {
}
