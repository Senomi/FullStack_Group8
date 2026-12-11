package com.sis.analytics.integration.port.dto;

import java.time.LocalDate;

/**
 * A disciplinary record (owned by Member 01).
 *
 * @param incidentDate the record's date; the Dean's List checks whether it falls inside the academic year
 * @param status       OPEN, UNDER_REVIEW or RESOLVED (informational for Member 04)
 */
public record DisciplinaryRecordInfo(
        Long id,
        Long studentId,
        LocalDate incidentDate,
        DisciplinarySeverity severity,
        String status) {
}
