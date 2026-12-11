package com.sis.analytics.support.exception;

/** 401: nobody is logged in. */
public class AnalyticsUnauthorizedException extends AnalyticsException {

    private static final long serialVersionUID = 1L;

    public AnalyticsUnauthorizedException(String message) {
        super(401, message);
    }
}
