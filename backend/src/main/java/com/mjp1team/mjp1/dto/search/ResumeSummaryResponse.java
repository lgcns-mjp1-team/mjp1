package com.mjp1team.mjp1.search.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ResumeSummaryResponse(
        Long id,
        String candidateName,
        String title,
        List<String> skills,
        Integer careerYears,
        String location,
        LocalDateTime updatedAt
) {}