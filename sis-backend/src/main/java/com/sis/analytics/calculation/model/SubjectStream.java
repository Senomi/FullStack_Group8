package com.sis.analytics.calculation.model;

import java.util.Locale;

/**
 * Subject stream, as stored on each subject by Member 02.
 * <p>
 * COMPUTER_SCIENCE subjects feed the Computer Science GPA, ELECTRONICS subjects feed the
 * Electronics GPA and COMMON subjects feed only the overall CGPA (section 6.2 / 8.2).
 * This is Member 04's own copy of the values; real adapters map Member 02's enum by name.
 */
public enum SubjectStream {
    COMPUTER_SCIENCE,
    ELECTRONICS,
    COMMON;

    /**
     * Parses a stream GPA path value. Accepts {@code CS}, {@code COMPUTER_SCIENCE},
     * {@code COMPUTER-SCIENCE}, {@code ELECTRONICS} and {@code ELEC} (any case).
     * COMMON is rejected because there is no "common GPA".
     *
     * @throws IllegalArgumentException when the value is not a GPA stream
     */
    public static SubjectStream fromGpaPathValue(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Stream is required (CS or ELECTRONICS)");
        }
        String normalised = value.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        return switch (normalised) {
            case "CS", "COMPUTER_SCIENCE" -> COMPUTER_SCIENCE;
            case "ELECTRONICS", "ELEC", "EL" -> ELECTRONICS;
            default -> throw new IllegalArgumentException(
                    "Unknown stream '" + value + "'. Use CS or ELECTRONICS");
        };
    }

    /**
     * Parses any stream value including COMMON (used by admin filters).
     *
     * @throws IllegalArgumentException when the value is not a stream
     */
    public static SubjectStream fromFilterValue(String value) {
        if (value != null && "COMMON".equalsIgnoreCase(value.trim())) {
            return COMMON;
        }
        return fromGpaPathValue(value);
    }
}
