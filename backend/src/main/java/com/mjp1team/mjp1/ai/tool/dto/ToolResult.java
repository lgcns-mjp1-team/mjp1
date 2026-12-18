package com.mjp1team.mjp1.ai.tool.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

// 목록형 Tool 결과. 결과가 없거나 권한이 없으면 message 로 안내한다
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ToolResult<T>(Long totalCount, List<T> items, String message) {

    public static <T> ToolResult<T> of(List<T> items) {
        return new ToolResult<>(null, items, null);
    }

    public static <T> ToolResult<T> of(long totalCount, List<T> items) {
        return new ToolResult<>(totalCount, items, null);
    }

    public static <T> ToolResult<T> message(String message) {
        return new ToolResult<>(null, List.of(), message);
    }
}
