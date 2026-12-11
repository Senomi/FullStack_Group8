package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.ResolvedSubject;
import com.sis.analytics.calculation.model.SemesterGpa;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Semester GPA (section 8.2): counted subjects of one curriculum semester, plus the
 * cumulative GPA up to and including that semester.
 * <p>
 * Subjects are grouped by where they sit in the curriculum (level + semester number), so a
 * repeat replaces the original attempt in its own semester.
 */
public class SemesterGpaCalculator {

    public List<SemesterGpa> calculate(List<ResolvedSubject> subjects) {
        Map<Integer, List<ResolvedSubject>> bySemester = new TreeMap<>();
        for (ResolvedSubject subject : subjects) {
            int key = subject.level() * 10 + subject.semesterNo();
            bySemester.computeIfAbsent(key, k -> new ArrayList<>()).add(subject);
        }

        List<SemesterGpa> result = new ArrayList<>();
        BigDecimal runningPoints = BigDecimal.ZERO;
        int runningCredits = 0;
        for (Map.Entry<Integer, List<ResolvedSubject>> entry : bySemester.entrySet()) {
            List<ResolvedSubject> group = entry.getValue();
            GpaFigure semester = GpaMath.weightedAverage(group);
            runningPoints = runningPoints.add(semester.gradePoints());
            runningCredits += semester.credits();
            GpaFigure cumulative = GpaMath.figure(runningPoints, runningCredits);
            int level = entry.getKey() / 10;
            int semesterNo = entry.getKey() % 10;
            result.add(new SemesterGpa(level, semesterNo, semester, cumulative, group.size()));
        }
        return result;
    }
}
