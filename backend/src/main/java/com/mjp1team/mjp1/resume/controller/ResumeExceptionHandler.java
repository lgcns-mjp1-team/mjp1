package com.mjp1team.mjp1.resume.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * 이력서 API 오류를 { success: false, message: "..." } 형태로 돌려준다 (프론트가 메시지를 화면에 보여줌)
 * - basePackages 로 이력서 기능에만 적용 → 다른 팀원 기능에는 영향 없음
 * TODO: 팀 공통 예외 처리(GlobalExceptionHandler)가 생기면 이 파일을 지우고 그쪽으로 합친다
 */
@RestControllerAdvice(basePackages = "com.mjp1team.mjp1.resume")
public class ResumeExceptionHandler {

    // 409 이미 있음, 404 없음 등
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleStatus(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode())
                .body(Map.of("success", false, "message", String.valueOf(e.getReason())));
    }

    // 400 @Valid 검증 실패 → 첫 번째 오류 메시지를 보여준다
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getDefaultMessage())
                .orElse("입력값을 확인해 주세요");
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", message));
    }
}
