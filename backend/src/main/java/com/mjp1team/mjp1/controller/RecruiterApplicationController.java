package com.mjp1team.mjp1.controller;

import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.dto.application.ApplicantResponse;
import com.mjp1team.mjp1.dto.application.StatusChangeRequest;
import com.mjp1team.mjp1.service.RecruiterApplicationService;
// ApiResponse 의 실제 패키지로 import 하세요
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('RECRUITER')")
public class RecruiterApplicationController {

    private final RecruiterApplicationService service;

    @GetMapping("/api/job-postings/{postingId}/applications")
    public ApiResponse<Page<ApplicantResponse>> getApplicants(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long postingId,
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ApiResponse.ok(service.getApplicants(memberId, postingId, pageable));
    }

    @PatchMapping("/api/applications/{applicationId}/status")
    public ApiResponse<ApplicantResponse> changeStatus(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long applicationId,
            @Valid @RequestBody StatusChangeRequest request) {
        return ApiResponse.ok(service.changeStatus(memberId, applicationId, request));
    }
}