package com.mjp1team.mjp1.search.util;

import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageableUtils {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;
    private static final String FALLBACK_SORT_FIELD = "id";

    private PageableUtils() {}

    public static Pageable createSafePageable(
            int page,
            int size,
            String sortParam,
            Set<String> allowedFields,
            String defaultField
    ) {
        Set<String> safeAllowedFields = (allowedFields == null) ? Set.of() : allowedFields;

        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0) ? DEFAULT_PAGE_SIZE : Math.min(size, MAX_PAGE_SIZE);

        String field = safeAllowedFields.contains(defaultField) ? defaultField : FALLBACK_SORT_FIELD;
        Sort.Direction direction = Sort.Direction.DESC;

        if (sortParam != null && !sortParam.isBlank()) {
            String[] parts = sortParam.split(",", -1);
            String requestedField = parts[0].trim();
            if (!requestedField.isEmpty() && safeAllowedFields.contains(requestedField)) {
                field = requestedField;
            }
            if (parts.length > 1) {
                String requestedDir = parts[1].trim();
                if ("asc".equalsIgnoreCase(requestedDir)) {
                    direction = Sort.Direction.ASC;
                } else if ("desc".equalsIgnoreCase(requestedDir)) {
                    direction = Sort.Direction.DESC;
                }
            }
        }

        return PageRequest.of(safePage, safeSize, Sort.by(direction, field));
    }
}