package com.mjp1team.mjp1.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // 공통
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 리소스를 찾을 수 없습니다."),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다."),

    // 회원
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다."),
    // 이메일 or 비밀번호 둘 다 틀려도 여기로
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다."),

    // 여기 자기 도메인 코드를 추가 (예: RESUME_NOT_FOUND)
    // 이력서
    RESUME_NOT_FOUND(HttpStatus.NOT_FOUND, "등록된 이력서가 없습니다."),
    RESUME_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 등록된 이력서가 있습니다."),
    RESUME_HAS_APPLICATIONS(HttpStatus.CONFLICT, "지원 내역이 있는 이력서는 삭제할 수 없습니다."),

    // 채용 공고
    JOB_POSTING_NOT_FOUND(HttpStatus.NOT_FOUND, "채용공고를 찾을 수 없습니다."),
    JOB_POSTING_FORBIDDEN(HttpStatus.FORBIDDEN, "본인이 등록한 공고만 관리할 수 있습니다."),
    JOB_POSTING_CLOSED(HttpStatus.CONFLICT, "마감된 공고는 수정할 수 없습니다."),

    // 지원
    APPLICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "지원 내역을 찾을 수 없습니다."),
    APPLICATION_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 지원한 공고입니다."),
    APPLICATION_POSTING_CLOSED(HttpStatus.CONFLICT, "마감된 공고에는 지원할 수 없습니다."),
    APPLICATION_RESUME_REQUIRED(HttpStatus.BAD_REQUEST, "이력서를 먼저 등록해 주세요."),
    APPLICATION_CANNOT_CANCEL(HttpStatus.CONFLICT, "결과가 나온 지원은 취소할 수 없습니다."),
    APPLICATION_ALREADY_DECIDED(HttpStatus.CONFLICT, "이미 결과가 나온 지원입니다."),
    APPLICATION_STATUS_INVALID(HttpStatus.BAD_REQUEST, "서류합격 또는 불합격으로만 변경할 수 있습니다."),

    // AI
    AI_CALL_FAILED(HttpStatus.BAD_GATEWAY, "AI 응답을 받지 못했습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String message;
}