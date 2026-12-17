package com.mjp1team.mjp1.ai.chat.dto;

import java.util.List;

public record ChatResponse(
        String conversationId,
        String answer,
        List<JobPostingRef> jobPostings
) {

    public record JobPostingRef(Long jobPostingId, String companyName, String title) {}
}
