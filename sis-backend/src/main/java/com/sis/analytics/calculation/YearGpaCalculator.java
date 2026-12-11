package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.ResolvedSubject;
import com.sis.analytics.calculation.model.YearGpa;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Year GPA (section 8.2): all counted subjects of one level, with the change from the previous year. */
public class YearGpaCalculator {

    public List<YearGpa> calculate(List<ResolvedSubject> subjects) {
        Map<Integer, List<ResolvedSubject>> byLevel = new TreeMap<>();
        for (ResolvedSubject subject : subjects) {
            byLevel.computeIfAbsent(subject.level(), k -> new ArrayList<>()).add(subject);
        }
        List<YearGpa> result = new ArrayList<>();
        BigDecimal previous = null;
        for (Map.Entry<Integer, List<ResolvedSubject>> entry : byLevel.entrySet()) {
            GpaFigure figure = GpaMath.weightedAverage(entry.getValue());
            BigDecimal change = null;
            if (previous != null && figure.gpa() != null) {
                change = figure.gpa().subtract(previous);
            }
            result.add(new YearGpa(entry.getKey(), figure, change));
            if (figure.gpa() != null) {
                previous = figure.gpa();
            }
        }
        return result;
    }
}
