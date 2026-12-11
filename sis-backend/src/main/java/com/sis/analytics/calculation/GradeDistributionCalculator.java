package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.GradeBand;
import com.sis.analytics.calculation.model.GradeCount;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.calculation.model.ResolvedSubject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Grade counts for bar and doughnut charts (section 8.3). */
public class GradeDistributionCalculator {

    private final GradingScheme scheme;

    public GradeDistributionCalculator(GradingScheme scheme) {
        this.scheme = scheme;
    }

    /**
     * Student view: the effective grade of every counted subject. Every grade that counts in
     * GPA is listed (zero counts included) in scale order.
     */
    public List<GradeCount> forStudent(Collection<ResolvedSubject> subjects) {
        Map<String, Long> counts = emptyCounts(true);
        for (ResolvedSubject subject : subjects) {
            if (subject.countedInGpa()) {
                counts.merge(subject.effectiveGrade(), 1L, Long::sum);
            }
        }
        return toList(counts);
    }

    /** Admin view: counts of raw published grades, every grade on the scale listed (MC included). */
    public List<GradeCount> forGrades(Collection<String> grades) {
        Map<String, Long> counts = emptyCounts(false);
        for (String grade : grades) {
            scheme.find(grade).ifPresent(band -> counts.merge(band.grade(), 1L, Long::sum));
        }
        return toList(counts);
    }

    private Map<String, Long> emptyCounts(boolean gpaGradesOnly) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (GradeBand band : scheme.bands()) {
            if (!gpaGradesOnly || band.countsInGpa()) {
                counts.put(band.grade(), 0L);
            }
        }
        return counts;
    }

    private static List<GradeCount> toList(Map<String, Long> counts) {
        List<GradeCount> list = new ArrayList<>();
        counts.forEach((grade, count) -> list.add(new GradeCount(grade, count)));
        return list;
    }
}
