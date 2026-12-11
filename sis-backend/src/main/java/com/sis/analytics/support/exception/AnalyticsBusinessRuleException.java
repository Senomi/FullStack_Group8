package com.sis.analytics.support.exception;

/** 422: a business rule failed; the message names the rule (section 11.7). */
public class AnalyticsBusinessRuleException extends AnalyticsException {

    private static final long serialVersionUID = 1L;

    public AnalyticsBusinessRuleException(String message) {
        super(422, message);
    }
}
