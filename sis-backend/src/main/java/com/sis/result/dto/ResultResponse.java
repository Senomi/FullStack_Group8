package com.sis.result.dto;

import java.time.LocalDateTime;

public record ResultResponse<T>(boolean success, String message, T data, LocalDateTime timestamp) {
    public static <T> ResultResponse<T> ok(String message, T data) {
        return new ResultResponse<>(true, message, data, LocalDateTime.now());
    }
}
