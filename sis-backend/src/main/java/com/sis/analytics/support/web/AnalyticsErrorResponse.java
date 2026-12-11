package com.sis.analytics.support.web;

import java.time.LocalDateTime;

/**
 * The team's standard error shape:
 * {@code { "success": false, "status": 400, "error": "Bad Request", "message": "...", "path": "...", "timestamp": "..." }}.
 */
public record AnalyticsErrorResponse(
        boolean success,
        int status,
        String error,
        String message,
        String path,
        LocalDateTime timestamp) {

    public static AnalyticsErrorResponse of(int status, String error, String message, String path) {
        return new AnalyticsErrorResponse(false, status, error, message, path, LocalDateTime.now());
    }
}
