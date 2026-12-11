package com.sis.analytics.transcript.model;

import java.math.BigDecimal;

/** Year GPA line on a transcript. */
public record TranscriptYear(int level, BigDecimal gpa, int credits) {
}
