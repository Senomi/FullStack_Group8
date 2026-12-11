package com.sis.analytics.support.web;

import com.sis.analytics.support.exception.AnalyticsException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Writes the standard error JSON for the analytics controllers only
 * ({@code basePackages = "com.sis.analytics"}), so it never changes how teammates' errors look.
 * Stack traces are logged, never returned (team rule f).
 */
@RestControllerAdvice(basePackages = "com.sis.analytics")
public class AnalyticsExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsExceptionHandler.class);

    @ExceptionHandler(AnalyticsException.class)
    public ResponseEntity<AnalyticsErrorResponse> handleAnalytics(AnalyticsException ex, HttpServletRequest request) {
        return build(ex.getStatus(), ex.getMessage(), request);
    }

    /** Thrown by @PreAuthorize once Member 01 switches method security on. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<AnalyticsErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return build(403, "You do not have permission to use this endpoint", request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<AnalyticsErrorResponse> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return build(401, "Authentication is required", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AnalyticsErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                                   HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return build(400, message.isEmpty() ? "Request validation failed" : message, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<AnalyticsErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex,
                                                                         HttpServletRequest request) {
        return build(400, "Missing request parameter '" + ex.getParameterName() + "'", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<AnalyticsErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                                     HttpServletRequest request) {
        return build(400, "Invalid value for '" + ex.getName() + "'", request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<AnalyticsErrorResponse> handleUnreadable(HttpMessageNotReadableException ex,
                                                                   HttpServletRequest request) {
        return build(400, "Request body is missing or not valid JSON", request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<AnalyticsErrorResponse> handleIllegalArgument(IllegalArgumentException ex,
                                                                        HttpServletRequest request) {
        return build(400, ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<AnalyticsErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse springMvcError) {
            // Spring MVC's own exceptions (for example 415 Unsupported Media Type) keep their status.
            int status = springMvcError.getStatusCode().value();
            return build(status, ex.getMessage(), request);
        }
        log.error("Unexpected error in analytics endpoint {}", request.getRequestURI(), ex);
        return build(500, "An unexpected error occurred", request);
    }

    private static ResponseEntity<AnalyticsErrorResponse> build(int status, String message, HttpServletRequest request) {
        HttpStatus httpStatus = HttpStatus.valueOf(status);
        return ResponseEntity.status(httpStatus)
                .body(AnalyticsErrorResponse.of(status, httpStatus.getReasonPhrase(), message, request.getRequestURI()));
    }
}
