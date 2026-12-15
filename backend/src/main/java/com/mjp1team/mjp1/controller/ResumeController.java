package com.mjp1team.mjp1.controller;

import com.mjp1team.mjp1.dto.ApiResponse;
import com.mjp1team.mjp1.dto.resume.ResumeDTO;
import com.mjp1team.mjp1.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 내 이력서 API (/api/resumes/me)
 * - URL 에 이력서 id 를 받지 않고, 항상 "로그인한 사람"의 이력서만 다룬다 → 남의 이력서에 접근할 길이 없음
 * - 로그인한 회원 번호는 JWT 토큰에서 꺼낸다 (@AuthenticationPrincipal = JwtAuthenticationFilter 가 넣어 둔 회원 ID)
 * - 구직자(SEEKER)만 사용 가능. 채용담당자가 부르면 403
 */
@RestController
@RequestMapping("/api/resumes/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SEEKER')")
public class ResumeController {

    private final ResumeService resumeService;

    // 등록 → 201 Created
    @PostMapping
    public ResponseEntity<ApiResponse<ResumeDTO.Response>> create(
            @AuthenticationPrincipal Long memberId,
            @Valid @RequestBody ResumeDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(resumeService.createMyResume(memberId, request), "이력서가 등록되었습니다."));
    }

    // 조회 → 200 OK (없으면 404)
    @GetMapping
    public ResponseEntity<ApiResponse<ResumeDTO.Response>> get(@AuthenticationPrincipal Long memberId) {
        return ResponseEntity.ok(ApiResponse.ok(resumeService.getMyResume(memberId)));
    }

    // 수정 → 200 OK
    @PutMapping
    public ResponseEntity<ApiResponse<ResumeDTO.Response>> update(
            @AuthenticationPrincipal Long memberId,
            @Valid @RequestBody ResumeDTO.Request request) {
        return ResponseEntity.ok(ApiResponse.ok(resumeService.updateMyResume(memberId, request), "이력서가 수정되었습니다."));
    }

    // 삭제 → 204 No Content
    @DeleteMapping
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Long memberId) {
        resumeService.deleteMyResume(memberId);
        return ResponseEntity.noContent().build();
    }
}
