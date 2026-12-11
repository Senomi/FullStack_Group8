package com.sis.analytics.integration.port.dto;

/**
 * A student profile as Member 04 needs it (owned by Member 01).
 *
 * @param userId     id of the linked user account
 * @param courseId   degree programme (Member 02 course)
 * @param intakeYear batch, for example 2022 from SC/2022/001; drives batch ranking
 */
public record StudentInfo(
        Long id,
        Long userId,
        String registrationNo,
        String fullName,
        Long courseId,
        Integer intakeYear,
        StudentStatus status) {

    public boolean isActive() {
        return status == StudentStatus.ACTIVE;
    }
}
