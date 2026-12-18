package com.mjp1team.mjp1.controller;

import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.dto.posting.JobPostingDTO;
import com.mjp1team.mjp1.dto.search.PageResponse;
import org.springframework.data.domain.Pageable;
import com.mjp1team.mjp1.service.JobPostingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 채용공고 API (/api/job-postings)
 * - 로그인한 회원 번호는 JWT 토큰에서 꺼낸다 (@AuthenticationPrincipal)
 * - 등록·수정·마감은 채용담당자(RECRUITER)만, 상세 조회는 로그인한 누구나
 * - 수정·마감은 Service 에서 "본인 공고인지" 한 번 더 확인한다 (아니면 403 에러)
 */
@RestController
@RequestMapping("/api/job-postings")
@RequiredArgsConstructor
public class JobPostingController {

    private final JobPostingService jobPostingService;

    // 등록 → 201 Created
    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')") //채용담당자만 등록 가능
    public ResponseEntity<ApiResponse<JobPostingDTO.Response>> create(
            @AuthenticationPrincipal Long memberId,
            @Valid @RequestBody JobPostingDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(jobPostingService.createJobPosting(memberId, request), "채용공고가 등록되었습니다."));
    }

    // 내 공고 목록 → 200 OK (status: ALL / OPEN / CLOSED, 기본값 ALL)
    @GetMapping("/me")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApiResponse<PageResponse<JobPostingDTO.Response>>> getMyJobPostings(
            @AuthenticationPrincipal Long memberId,
            @RequestParam(defaultValue = "ALL") String status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(jobPostingService.getMyJobPostings(memberId, status, pageable)));
    }

    // 상세 조회 → 200 OK (없으면 404). 작성자가 보면 지원자 수도 함께
    @GetMapping("/{jobPostingId}")
    public ResponseEntity<ApiResponse<JobPostingDTO.Response>> get(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long jobPostingId) {
        return ResponseEntity.ok(ApiResponse.ok(jobPostingService.getJobPosting(memberId, jobPostingId)));
    }

    // 수정 → 200 OK (남의 공고 403, 마감된 공고 409)
    @PutMapping("/{jobPostingId}")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApiResponse<JobPostingDTO.Response>> update(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long jobPostingId,
            @Valid @RequestBody JobPostingDTO.Request request) {
        return ResponseEntity.ok(ApiResponse.ok(
                jobPostingService.updateJobPosting(memberId, jobPostingId, request), "채용공고가 수정되었습니다."));
    }

    // 마감 → 200 OK (남의 공고 403)
    @PatchMapping("/{jobPostingId}/close")
    @PreAuthorize("hasRole('RECRUITER')")
    public ResponseEntity<ApiResponse<JobPostingDTO.Response>> close(
            @AuthenticationPrincipal Long memberId,
            @PathVariable Long jobPostingId) {
        return ResponseEntity.ok(ApiResponse.ok(
                jobPostingService.closeJobPosting(memberId, jobPostingId), "채용공고가 마감되었습니다."));
    }

}