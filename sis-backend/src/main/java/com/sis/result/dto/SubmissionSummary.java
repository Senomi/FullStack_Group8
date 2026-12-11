package com.sis.result.dto;

import java.math.BigDecimal;
import java.util.Map;

public record SubmissionSummary(long students, BigDecimal passRate, BigDecimal meanMark,
                                Map<String, Long> gradeSpread) {}
