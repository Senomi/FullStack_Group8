package com.sis.analytics.integration.port.dto;

/** Disciplinary severity from section 5.3 (Member 01). */
public enum DisciplinarySeverity {
    MINOR,
    MAJOR,
    SEVERE;

    /** MAJOR and SEVERE records exclude a student from that year's Dean's List. */
    public boolean blocksDeansList() {
        return this == MAJOR || this == SEVERE;
    }
}
