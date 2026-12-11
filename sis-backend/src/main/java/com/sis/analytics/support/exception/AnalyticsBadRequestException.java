package com.sis.analytics.support.exception;

/** 400: the request itself is invalid (bad id, unknown stream, malformed filter). */
public class AnalyticsBadRequestException extends AnalyticsException {

    private static final long serialVersionUID = 1L;

    public AnalyticsBadRequestException(String message) {
        super(400, message);
    }
}
