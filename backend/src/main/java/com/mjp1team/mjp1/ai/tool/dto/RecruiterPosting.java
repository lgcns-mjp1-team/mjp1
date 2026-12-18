package com.mjp1team.mjp1.ai.tool.dto;

import com.mjp1team.mjp1.entity.JobPosting;

import java.time.LocalDate;

public record RecruiterPosting(
        Long jobPostingId,
        String title,
        String jobCategory,
        String requiredSkills,
        Integer minCareerYears,
        String location,
        LocalDate deadline,
        boolean open
) {
    public static RecruiterPosting from(JobPosting p) {
        return new RecruiterPosting(p.getId(), p.getTitle(), p.getJobCategory(), p.getRequiredSkills(),
                p.getMinCareerYears(), p.getLocation(), p.getDeadline(), p.isOpen());
    }
}
