package com.sis.analytics.deanslist.entity;

/** Why a student is not on a Dean's List (section 8.5), in the order they are reported. */
public enum ExclusionReason {
    INACTIVE,
    DISCIPLINARY,
    INCOMPLETE_RESULTS,
    REPEAT_ATTEMPT,
    FAILED_SUBJECT,
    LOW_GPA
}
