package com.sis.analytics.calculation.model;

import java.util.List;

/**
 * Computer Science or Electronics GPA.
 *
 * @param subjects resolved subjects of the stream (counted and not counted), for display
 */
public record StreamGpa(SubjectStream stream, GpaFigure figure, List<ResolvedSubject> subjects) {

    /** False when the student has no counted credits in this stream (for example a CS-only programme). */
    public boolean applicable() {
        return figure.hasCredits();
    }
}
