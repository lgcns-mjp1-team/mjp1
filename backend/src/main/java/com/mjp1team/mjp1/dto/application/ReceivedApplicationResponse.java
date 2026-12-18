package com.mjp1team.mjp1.dto.application;

import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.ApplicationStatus;

import java.time.LocalDateTime;

/**
 * 채용담당자가 "전체 지원자" 화면에서 보는 한 줄
 * (공고별 지원자 목록 응답에 공고 id·제목이 더해진 모양)
 */
public record ReceivedApplicationResponse(
        Long applicationId,
        Long jobPostingId,
        String jobTitle,
        String applicantName,
        String resumeTitle,
        ApplicationStatus status,
        String statusLabel,
        LocalDateTime appliedAt
) {
    public static ReceivedApplicationResponse from(Application a) {
        return new ReceivedApplicationResponse(
                a.getId(),
                a.getJobPosting().getId(),
                a.getJobPosting().getTitle(),
                a.getResume().getMember().getName(),
                a.getResumeTitle(),
                a.getStatus(),
                a.getStatus().getLabel(),
                a.getCreatedAt()
        );
    }
}
