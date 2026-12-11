package com.sis.analytics.lookup.dto;

import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.integration.port.dto.StudentStatus;

/** Lightweight student entry for dropdowns and pickers. */
public record LookupStudentResponse(Long id, String registrationNo, String fullName, Integer intakeYear,
                                    StudentStatus status) {

    public static LookupStudentResponse from(StudentInfo student) {
        return new LookupStudentResponse(student.id(), student.registrationNo(), student.fullName(),
                student.intakeYear(), student.status());
    }
}
