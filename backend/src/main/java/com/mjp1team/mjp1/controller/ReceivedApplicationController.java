package com.mjp1team.mjp1.controller;

import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.dto.application.ReceivedApplicationResponse;
import com.mjp1team.mjp1.dto.search.PageResponse;
import com.mjp1team.mjp1.entity.ApplicationStatus;
import com.mjp1team.mjp1.service.ReceivedApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 채용담당자 전체 지원자 목록
 * GET /api/applications/received?status=APPLIED&page=0&size=10
 * 채용담당자(RECRUITER)만 가능. 구직자가 부르면 403
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/applications/received")
@PreAuthorize("hasRole('RECRUITER')")
public class ReceivedApplicationController {

    private final ReceivedApplicationService receivedApplicationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ReceivedApplicationResponse>>> getReceived(
            @AuthenticationPrincipal Long memberId,
            @RequestParam(required = false) ApplicationStatus status,   // APPLIED / PASSED / REJECTED, 없으면 전체
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        // 정렬은 Repository 쿼리의 order by 로 한다
        return ResponseEntity.ok(ApiResponse.ok(
                receivedApplicationService.getReceived(memberId, status, PageRequest.of(page, size))));
    }
}
