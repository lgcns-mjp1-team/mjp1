package com.mjp1team.mjp1.ai.tool.dto;

import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.JobPosting;

public record MyAppliedPosting(
        Long postingId,
        String company,
        String position,
        String status
) {

    public static MyAppliedPosting from(Application application) {
        JobPosting jobPosting = application.getJobPosting();
        return new MyAppliedPosting(
                jobPosting.getId(),
                jobPosting.getCompanyName(),
                jobPosting.getTitle(),
                application.getStatus().getLabel()
        );
    }
}
