package com.sis.analytics.integration.port;

import com.sis.analytics.integration.port.dto.StudentInfo;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Student profiles (Member 01: StudentService). Read-only.
 */
public interface StudentDirectoryPort {

    Optional<StudentInfo> findById(Long studentId);

    List<StudentInfo> findByIds(Collection<Long> studentIds);

    /** Every student of one batch, any status. */
    List<StudentInfo> findByIntakeYear(int intakeYear);

    /** Every student, any status. */
    List<StudentInfo> findAll();
}
