package com.sis.analytics.support.exception;

/**
 * Base class of the analytics module's errors. Each subclass maps to one HTTP status in
 * {@code AnalyticsExceptionHandler}, which writes the team's standard error JSON.
 */
public abstract class AnalyticsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int status;

    protected AnalyticsException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
