package com.university.sfis.common.dto;

import java.time.Instant;
import org.springframework.http.HttpStatus;

/**
 * Standard error envelope produced by the global exception handler.
 */
public record ErrorResponse(boolean success, int status, String error, String message, String path,
                            Instant timestamp) {

    public static ErrorResponse of(HttpStatus status, String message, String path) {
        return new ErrorResponse(false, status.value(), status.getReasonPhrase(), message, path,
                Instant.now());
    }
}
