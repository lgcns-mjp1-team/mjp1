package com.mjp1team.mjp1.dto.search;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.springframework.data.domain.Page;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public PageResponse {
        content = (content == null) ? List.of() : Collections.unmodifiableList(content);
    }

    public static <T> PageResponse<T> from(Page<T> pageData) {
        Objects.requireNonNull(pageData, "pageData must not be null");
        return new PageResponse<>(
                pageData.getContent(),
                pageData.getNumber(), // 1-based가 필요하면 pageData.getNumber() + 1
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isFirst(),
                pageData.isLast()
        );
    }
}