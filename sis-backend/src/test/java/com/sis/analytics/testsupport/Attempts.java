package com.sis.analytics.testsupport;

import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.calculation.model.SubjectStream;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Builds {@link ResultAttempt}s for tests. Sitting order is given by the semester id. */
public final class Attempts {

    private static long nextResultId = 1;

    private Attempts() {
    }

    /** A first-sitting GPA subject of one student, sat in curriculum semester (level, semesterNo). */
    public static ResultAttempt attempt(long subjectId, String code, int credits, int level, int semesterNo,
                                        SubjectStream stream, String grade) {
        long semesterId = (level - 1) * 2L + semesterNo;
        return sat(subjectId, code, credits, level, semesterNo, stream, true, semesterId, grade);
    }

    /** Full control over the sitting semester and the GPA flag. */
    public static ResultAttempt sat(long subjectId, String code, int credits, int level, int semesterNo,
                                    SubjectStream stream, boolean gpaSubject, long sittingSemesterId, String grade) {
        long academicYearId = (sittingSemesterId + 1) / 2;
        return new ResultAttempt(nextResultId++, 1L, subjectId, code, code + " name", credits, level, semesterNo,
                stream, gpaSubject, sittingSemesterId, academicYearId, sittingSemesterId, grade,
                marksFor(grade), LocalDateTime.of(2026, 1, 1, 10, 0).plusDays(sittingSemesterId));
    }

    private static BigDecimal marksFor(String grade) {
        return switch (grade) {
            case "A+" -> new BigDecimal("90");
            case "A" -> new BigDecimal("80");
            case "A-" -> new BigDecimal("72");
            case "B+" -> new BigDecimal("67");
            case "B" -> new BigDecimal("62");
            case "B-" -> new BigDecimal("57");
            case "C+" -> new BigDecimal("52");
            case "C" -> new BigDecimal("47");
            case "C-" -> new BigDecimal("42");
            case "D+" -> new BigDecimal("37");
            case "D" -> new BigDecimal("32");
            case "E" -> new BigDecimal("20");
            default -> null; // AB and MC carry no marks
        };
    }
}
