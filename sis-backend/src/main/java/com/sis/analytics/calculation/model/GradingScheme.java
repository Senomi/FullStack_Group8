package com.sis.analytics.calculation.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The faculty's grading scale as an immutable lookup object.
 * <p>
 * Built from the {@code grading_scale} table (see {@code lookup.service.GradingScaleService})
 * so grade boundaries and points can change without code changes.
 */
public final class GradingScheme {

    private final List<GradeBand> bands;
    private final Map<String, GradeBand> byGrade;

    public GradingScheme(List<GradeBand> bands) {
        if (bands == null || bands.isEmpty()) {
            throw new IllegalArgumentException("A grading scheme needs at least one grade band");
        }
        List<GradeBand> sorted = new ArrayList<>(bands);
        sorted.sort(Comparator.comparingInt(GradeBand::sortOrder));
        Map<String, GradeBand> index = new LinkedHashMap<>();
        for (GradeBand band : sorted) {
            index.put(normalise(band.grade()), band);
        }
        this.bands = Collections.unmodifiableList(sorted);
        this.byGrade = Collections.unmodifiableMap(index);
    }

    /** All bands, best grade first. */
    public List<GradeBand> bands() {
        return bands;
    }

    public Optional<GradeBand> find(String grade) {
        if (grade == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(byGrade.get(normalise(grade)));
    }

    /** Returns the band for a grade, or throws when the grade is not on the scale. */
    public GradeBand require(String grade) {
        return find(grade).orElseThrow(
                () -> new IllegalArgumentException("Grade '" + grade + "' is not on the grading scale"));
    }

    public boolean isKnown(String grade) {
        return find(grade).isPresent();
    }

    /** Grade for a whole-mark total, for example 74 to A- and 75 to A with the default scale. */
    public Optional<GradeBand> forMarks(int marks) {
        for (GradeBand band : bands) {
            if (band.covers(marks)) {
                return Optional.of(band);
            }
        }
        return Optional.empty();
    }

    /** Grade point of a grade, or {@code null} when the grade carries no points (MC) or is unknown. */
    public BigDecimal pointsFor(String grade) {
        return find(grade).map(GradeBand::gradePoint).orElse(null);
    }

    /** True when the grade is a real attempt with points (AB counts, MC does not). */
    public boolean hasPoints(String grade) {
        return find(grade).map(GradeBand::hasPoints).orElse(false);
    }

    public boolean countsInGpa(String grade) {
        return find(grade).map(GradeBand::countsInGpa).orElse(false);
    }

    public boolean isPassing(String grade) {
        return find(grade).map(GradeBand::passing).orElse(false);
    }

    /** Position of the grade on the scale (0 = best); unknown grades sort last. */
    public int orderOf(String grade) {
        return find(grade).map(GradeBand::sortOrder).orElse(Integer.MAX_VALUE);
    }

    /** Canonical spelling of a grade code (upper case, trimmed). */
    public static String normalise(String grade) {
        return grade == null ? null : grade.trim().toUpperCase(Locale.ROOT);
    }
}
