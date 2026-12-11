package com.sis.analytics.calculation.model;

/**
 * GPA of one curriculum semester (level + semester number) and the cumulative GPA up to it.
 *
 * @param subjectCount subjects in that semester, non-GPA and MC subjects included
 */
public record SemesterGpa(int level, int semesterNo, GpaFigure semester, GpaFigure cumulative, int subjectCount) {

    public String label() {
        return "Year " + level + " Semester " + semesterNo;
    }
}
