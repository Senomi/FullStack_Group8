package com.sis.analytics.integration.port.dto;

import com.sis.analytics.calculation.model.SubjectStream;

/**
 * A subject (owned by Member 02). Stream and credits are explicit fields, never parsed
 * from the subject code.
 *
 * @param level      year of study the subject belongs to (1 to 4)
 * @param semesterNo semester of that year (1 or 2)
 * @param gpaSubject the isGpaSubject flag
 */
public record SubjectInfo(
        Long id,
        String code,
        String name,
        int credits,
        int level,
        int semesterNo,
        SubjectStream stream,
        boolean gpaSubject,
        Long courseId) {
}
