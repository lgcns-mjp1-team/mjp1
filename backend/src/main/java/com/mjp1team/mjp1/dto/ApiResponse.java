package com.mjp1team.mjp1.dto;

// DTO에 더 어울리는 record 사용
public record ApiResponse<T>(boolean success, T data, String message) {
    public static <T> ApiResponse<T> ok(T data){
        return new ApiResponse<>(true, data, null);
    }
    public static <T> ApiResponse<T> ok(T data, String message){
        return new ApiResponse<>(true, data, message);
    }
}
