package com.sis.analytics.integration.port;

import com.sis.analytics.integration.port.dto.RegisteredSubjectInfo;

import java.util.Collection;
import java.util.List;

/**
 * Semester registrations (Member 02: RegistrationService). Read-only; the Dean's List uses
 * it to check that every registered subject of the year has a published result.
 */
public interface RegistrationPort {

    /** Subjects in CONFIRMED registrations for the given semesters. */
    List<RegisteredSubjectInfo> findConfirmedRegistrations(Collection<Long> semesterIds);
}
