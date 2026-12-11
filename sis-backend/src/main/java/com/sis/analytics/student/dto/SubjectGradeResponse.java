package com.sis.analytics.student.dto;

import com.sis.analytics.calculation.model.ResolvedSubject;
import com.sis.analytics.calculation.model.SubjectStream;

import java.math.BigDecimal;

/** The counted grade of one subject. {@code grade} is the effective grade used for GPA. */
public record SubjectGradeResponse(
        String subjectCode,
        String subjectName,
        int credits,
        int level,
        int semesterNo,
        SubjectStream stream,
        String grade,
        String rawGrade,
        BigDecimal gradePoint,
        boolean gpaSubject,
        boolean countedInGpa,
        boolean repeat,
        boolean capped,
        boolean medicalResit) {

    public static SubjectGradeResponse from(ResolvedSubject subject) {
        return new SubjectGradeResponse(subject.subjectCode(), subject.subjectName(), subject.credits(),
                subject.level(), subject.semesterNo(), subject.stream(), subject.effectiveGrade(), subject.rawGrade(),
                subject.gradePoint(), subject.gpaSubject(), subject.countedInGpa(), subject.repeat(),
                subject.capped(), subject.medicalResit());
    }
}
