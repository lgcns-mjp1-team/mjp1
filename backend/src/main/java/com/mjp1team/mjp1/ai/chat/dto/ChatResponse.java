package com.mjp1team.mjp1.ai.chat.dto;

import com.mjp1team.mjp1.ai.tool.dto.TalentCard;

import java.util.List;

public record ChatResponse(
        String conversationId,
        String answer,
        List<JobPostingRef> jobPostings,
        List<TalentCard> talents
) {

    public record JobPostingRef(Long jobPostingId, String companyName, String title) {}
}
