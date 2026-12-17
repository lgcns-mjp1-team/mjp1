package com.mjp1team.mjp1.ai.tool.dto;

import com.mjp1team.mjp1.entity.JobPosting;

import java.time.LocalDate;

public record JobPostingSummary(
        Long jobPostingId,
        String companyName,
        String title,
        String jobCategory,
        String requiredSkills,
        Integer minCareerYears,
        String location,
        LocalDate deadline,
        String recommendationReason
) {
    public static JobPostingSummary from(JobPosting posting) {
        return new JobPostingSummary(
                posting.getId(),
                posting.getCompanyName(),
                posting.getTitle(),
                posting.getJobCategory(),
                posting.getRequiredSkills(),
                posting.getMinCareerYears(),
                posting.getLocation(),
                posting.getDeadline(),
                null);
    }
}
