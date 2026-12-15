package com.mjp1team.mjp1.exception;

public record ErrorResponse(boolean success, ErrorBody error) {

    public record ErrorBody(String code, String message) {}

    public static ErrorResponse of(ErrorCode errorCode) {
        return new ErrorResponse(false, new ErrorBody(errorCode.name(), errorCode.getMessage()));
    }

    public static ErrorResponse of(ErrorCode errorCode, String message) {
        return new ErrorResponse(false, new ErrorBody(errorCode.name(), message));
    }
}