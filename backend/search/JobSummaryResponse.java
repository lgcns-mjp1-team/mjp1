package com.mjp1team.mjp1.search.dto;

import java.time.LocalDate;
import java.util.List;

public record JobSummaryResponse(
        Long id,
        String companyName,
        String title,
        List<String> requiredSkills,
        Integer careerYears,
        String location,
        LocalDate deadline
) {}