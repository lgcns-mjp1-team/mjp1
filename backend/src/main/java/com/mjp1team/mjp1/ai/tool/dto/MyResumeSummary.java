package com.mjp1team.mjp1.ai.tool.dto;

import java.util.List;

public record MyResumeSummary(
        Long resumeId,
        String title,
        int careerYears,
        List<String> skills
)
{

}
