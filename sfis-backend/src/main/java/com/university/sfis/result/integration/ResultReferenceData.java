package com.university.sfis.result.integration;

import java.util.Optional;

/**
 * Port implemented by the SIS student and academic modules.
 */
public interface ResultReferenceData {

    void verifyLecturerCanSubmit(Long lecturerUserId, Long courseId, Long semesterId,
                                 String academicYear, String examinationType);

    Optional<ResultStudentReference> findEligibleStudent(
            Long courseId, Long semesterId, String academicYear, String examinationType,
            String registrationNumber);

    Long findStudentIdForUser(Long userId);
}
