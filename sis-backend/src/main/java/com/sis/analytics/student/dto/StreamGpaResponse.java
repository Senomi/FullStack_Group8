package com.sis.analytics.student.dto;

import com.sis.analytics.calculation.model.StreamGpa;
import com.sis.analytics.calculation.model.SubjectStream;

import java.math.BigDecimal;
import java.util.List;

/**
 * Computer Science or Electronics GPA. {@code applicable} is false (and gpa {@code null}) when
 * the student has no counted credits in the stream, for example a Computer Science-only programme.
 */
public record StreamGpaResponse(
        SubjectStream stream,
        boolean applicable,
        BigDecimal gpa,
        int credits,
        BigDecimal gradePoints,
        List<SubjectGradeResponse> subjects) {

    public static StreamGpaResponse from(StreamGpa stream) {
        return new StreamGpaResponse(stream.stream(), stream.applicable(), stream.figure().gpa(),
                stream.figure().credits(), stream.figure().gradePoints(),
                stream.subjects().stream().map(SubjectGradeResponse::from).toList());
    }
}
