package com.mjp1team.mjp1.dto.application;

import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.ApplicationStatus;
import java.time.LocalDateTime;

public record ApplicantResponse(
        Long applicationId,
        Long resumeId,
        String applicantName,
        String resumeTitle,
        ApplicationStatus status,
        LocalDateTime appliedAt) {

    public static ApplicantResponse from(Application a) {
        return new ApplicantResponse(
                a.getId(),
                a.getResume().getId(),
                a.getResume().getMember().getName(),
                a.getResumeTitle(),
                a.getStatus(),
                a.getCreatedAt());
    }
}