package com.university.sfis.common.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/**
 * Standard paginated payload. Wrap it in {@link ApiResponse} at the controller boundary.
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages,
                              boolean last) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }
}
