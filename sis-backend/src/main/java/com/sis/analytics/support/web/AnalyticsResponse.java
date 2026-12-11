package com.sis.analytics.support.web;

import java.time.LocalDateTime;

/**
 * The team's standard success envelope (section 0 of the endpoint list):
 * {@code { "success": true, "message": "...", "data": { ... }, "timestamp": "..." }}.
 * <p>
 * Member 04's own copy, so the module does not depend on the shared {@code common} package
 * before it exists. The JSON shape is identical; swap to {@code common.dto.ApiResponse} at
 * integration if the team wants one class.
 */
public record AnalyticsResponse<T>(boolean success, String message, T data, LocalDateTime timestamp) {

    public static <T> AnalyticsResponse<T> ok(String message, T data) {
        return new AnalyticsResponse<>(true, message, data, LocalDateTime.now());
    }
}
