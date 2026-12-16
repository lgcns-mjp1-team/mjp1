package com.mjp1team.mjp1.dto.application;

import com.mjp1team.mjp1.dto.resume.ResumeDTO;
import com.mjp1team.mjp1.entity.Application;
import com.mjp1team.mjp1.entity.ApplicationStatus;
import com.mjp1team.mjp1.entity.JobPosting;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 지원 응답 DTO (팀 규칙: record)
 * - 지원하기는 URL 의 공고 번호만 있으면 되어서 요청 DTO 가 없다
 */
public class ApplicationDTO {

    // 지원 목록 한 줄
    public record Response(
            Long applicationId,
            Long jobPostingId,
            String companyName,
            String jobTitle,
            String location,
            LocalDate deadline,
            boolean postingOpen,          // 공고가 아직 모집 중인지
            ApplicationStatus status,
            String statusLabel,           // "지원완료" 같은 한글 이름
            boolean cancelable,           // 취소 버튼을 보여 줄지
            String resumeTitle,
            LocalDateTime appliedAt
    ) {
        public static Response from(Application a) {
            JobPosting p = a.getJobPosting();
            return new Response(
                    a.getId(),
                    p.getId(),
                    p.getCompanyName(),
                    p.getTitle(),
                    p.getLocation(),
                    p.getDeadline(),
                    p.isOpen(),
                    a.getStatus(),
                    a.getStatus().getLabel(),
                    a.isCancelable(),
                    a.getResumeTitle(),
                    a.getCreatedAt());
        }
    }

    // 지원 1건 상세: 목록 정보 + 지원 당시 이력서
    public record DetailResponse(
            Response application,
            ResumeDTO.Response resume
    ) {
    }
}
