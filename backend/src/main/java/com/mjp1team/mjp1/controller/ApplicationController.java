package com.mjp1team.mjp1.controller;

import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.dto.application.ApplicationDTO;
import com.mjp1team.mjp1.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 공고 지원 API (구직자 전용)
 * - 지원하기:   POST   /api/job-postings/{jobPostingId}/applications
 * - 내 지원 목록: GET    /api/applications/me
 * - 지원 상세:   GET    /api/applications/me/{applicationId}   (지원 당시 이력서 포함)
 * - 지원 취소:   DELETE /api/applications/me/{applicationId}
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SEEKER')")
public class ApplicationController {

    private final ApplicationService applicationService;

    // 지원하기 → 201
    @PostMapping("/job-postings/{jobPostingId}/applications")
    public ResponseEntity<ApiResponse<ApplicationDTO.Response>> apply(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long jobPostingId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(applicationService.apply(memberId, jobPostingId), "지원이 완료되었습니다."));
    }

    // 내 지원 목록 → 200
    @GetMapping("/applications/me")
    public ResponseEntity<ApiResponse<List<ApplicationDTO.Response>>> getMyApplications(
            @AuthenticationPrincipal Long memberId) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getMyApplications(memberId)));
    }

    // 지원 상세 → 200
    @GetMapping("/applications/me/{applicationId}")
    public ResponseEntity<ApiResponse<ApplicationDTO.DetailResponse>> getMyApplication(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long applicationId) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getMyApplication(memberId, applicationId)));
    }

    // 지원 취소 → 204
    @DeleteMapping("/applications/me/{applicationId}")
    public ResponseEntity<Void> cancel(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long applicationId) {
        applicationService.cancel(memberId, applicationId);
        return ResponseEntity.noContent().build();
    }
}
