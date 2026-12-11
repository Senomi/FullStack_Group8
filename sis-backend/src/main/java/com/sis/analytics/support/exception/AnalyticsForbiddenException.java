package com.sis.analytics.support.exception;

/** 403: the role is not allowed, or a student asked for another student's data. */
public class AnalyticsForbiddenException extends AnalyticsException {

    private static final long serialVersionUID = 1L;

    public AnalyticsForbiddenException(String message) {
        super(403, message);
    }
}
