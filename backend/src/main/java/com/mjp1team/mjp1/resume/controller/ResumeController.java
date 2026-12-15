package com.mjp1team.mjp1.resume.controller;

import com.mjp1team.mjp1.resume.dto.ResumeDTO;
import com.mjp1team.mjp1.resume.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 내 이력서 API (/api/resumes/me)
 * - URL 에 이력서 id 를 받지 않고, 항상 "로그인한 사람"의 이력서만 다룬다 → 남의 이력서에 접근할 길이 없음
 *
 * TODO(임시): 로그인 기능(김지윤 님)이 나오기 전이라 회원 번호를 X-User-Id 헤더로 받는다. 안 보내면 1번 회원.
 *       로그인 기능이 나오면 이 헤더 대신 토큰에서 꺼낸 로그인 사용자 번호로 바꾼다.
 */
@RestController
@RequestMapping("/api/resumes/me")
@RequiredArgsConstructor
public class ResumeController {

    private static final String TEMP_USER_HEADER = "X-User-Id";

    private final ResumeService resumeService;

    // 등록 → 201 Created
    @PostMapping
    public ResponseEntity<ResumeDTO.Response> create(
            @RequestHeader(value = TEMP_USER_HEADER, defaultValue = "1") Long userId,
            @Valid @RequestBody ResumeDTO.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.createMyResume(userId, request));
    }

    // 조회 → 200 OK (없으면 404)
    @GetMapping
    public ResponseEntity<ResumeDTO.Response> get(
            @RequestHeader(value = TEMP_USER_HEADER, defaultValue = "1") Long userId) {
        return ResponseEntity.ok(resumeService.getMyResume(userId));
    }

    // 수정 → 200 OK
    @PutMapping
    public ResponseEntity<ResumeDTO.Response> update(
            @RequestHeader(value = TEMP_USER_HEADER, defaultValue = "1") Long userId,
            @Valid @RequestBody ResumeDTO.Request request) {
        return ResponseEntity.ok(resumeService.updateMyResume(userId, request));
    }

    // 삭제 → 204 No Content
    @DeleteMapping
    public ResponseEntity<Void> delete(
            @RequestHeader(value = TEMP_USER_HEADER, defaultValue = "1") Long userId) {
        resumeService.deleteMyResume(userId);
        return ResponseEntity.noContent().build();
    }
}
