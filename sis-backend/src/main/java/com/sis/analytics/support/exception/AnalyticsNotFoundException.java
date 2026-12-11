package com.sis.analytics.support.exception;

/** 404: the student, subject, academic year or snapshot does not exist. */
public class AnalyticsNotFoundException extends AnalyticsException {

    private static final long serialVersionUID = 1L;

    public AnalyticsNotFoundException(String message) {
        super(404, message);
    }
}
