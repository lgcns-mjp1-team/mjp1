package com.mjp1team.mjp1.dto.application;

import com.mjp1team.mjp1.dto.resume.ResumeDTO;
import com.mjp1team.mjp1.entity.ApplicationStatus;

import java.time.LocalDateTime;

/**
 * 채용담당자가 보는 지원자 이력서 (지원 당시 기준)
 */
public record ApplicantResumeResponse(
        Long applicationId,
        Long jobPostingId,
        String jobTitle,
        String applicantName,
        ApplicationStatus status,
        String statusLabel,
        LocalDateTime appliedAt,
        ResumeDTO.Response resume     // 지원할 때 저장해 둔 이력서 (이후 수정 내용은 반영 안 됨)
) {
}
