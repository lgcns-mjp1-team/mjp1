package com.mjp1team.mjp1.controller;

import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.dto.application.ApplicantResumeResponse;
import com.mjp1team.mjp1.dto.resume.ResumeDTO;
import com.mjp1team.mjp1.service.ApplicationService;
import com.mjp1team.mjp1.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 채용담당자가 구직자 이력서를 보는 API
 * - 공개 이력서: 최신 이력서를 그대로 보여 준다 (비공개면 404)
 * - 지원자 이력서: 지원할 때 저장해 둔 "지원 당시 이력서"를 보여 준다 (내 공고 지원자만)
 * - 채용담당자(RECRUITER)만 사용 가능. 구직자가 부르면 403
 */
@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('RECRUITER')")
public class RecruiterResumeController {

    private final ResumeService resumeService;
    private final ApplicationService applicationService;

    // 공개 이력서 보기 (이력서 검색·인재 추천에서 연결)
    @GetMapping("/api/resumes/{resumeId}")
    public ResponseEntity<ApiResponse<ResumeDTO.PublicResponse>> getPublicResume(@PathVariable Long resumeId) {
        return ResponseEntity.ok(ApiResponse.ok(resumeService.getPublicResume(resumeId)));
    }

    // 지원자 이력서 보기 (지원자 관리에서 연결)
    @GetMapping("/api/applications/{applicationId}/resume")
    public ResponseEntity<ApiResponse<ApplicantResumeResponse>> getApplicantResume(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getApplicantResume(memberId, applicationId)));
    }
}
