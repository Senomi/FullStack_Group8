package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.DefaultGradingScheme;
import com.sis.analytics.calculation.model.DegreeClass;
import com.sis.analytics.calculation.model.DegreeClassBands;
import com.sis.analytics.calculation.model.GradingScheme;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Section 7.4 grading scale and section 8.2 degree class bands, with boundary values. */
class GradingSchemeTest {

    private final GradingScheme scheme = DefaultGradingScheme.scheme();

    @Test
    void marks74And75FallOnEitherSideOfTheABoundary() {
        assertThat(scheme.forMarks(74).orElseThrow().grade()).isEqualTo("A-");
        assertThat(scheme.forMarks(74).orElseThrow().gradePoint()).isEqualByComparingTo("3.7");
        assertThat(scheme.forMarks(75).orElseThrow().grade()).isEqualTo("A");
        assertThat(scheme.forMarks(75).orElseThrow().gradePoint()).isEqualByComparingTo("4.0");
    }

    @Test
    void otherBoundaries() {
        assertThat(scheme.forMarks(85).orElseThrow().grade()).isEqualTo("A+");
        assertThat(scheme.forMarks(84).orElseThrow().grade()).isEqualTo("A");
        assertThat(scheme.forMarks(40).orElseThrow().grade()).isEqualTo("C-");
        assertThat(scheme.forMarks(39).orElseThrow().grade()).isEqualTo("D+");
        assertThat(scheme.forMarks(30).orElseThrow().grade()).isEqualTo("D");
        assertThat(scheme.forMarks(29).orElseThrow().grade()).isEqualTo("E");
        assertThat(scheme.forMarks(0).orElseThrow().grade()).isEqualTo("E");
        assertThat(scheme.forMarks(101)).isEmpty();
    }

    @Test
    void specialGrades() {
        assertThat(scheme.pointsFor("AB")).isEqualByComparingTo("0.0");
        assertThat(scheme.countsInGpa("AB")).isTrue();
        assertThat(scheme.pointsFor("MC")).isNull();
        assertThat(scheme.countsInGpa("MC")).isFalse();
        assertThat(scheme.isPassing("C-")).isTrue();
        assertThat(scheme.isPassing("D+")).isFalse();
    }

    @Test
    void repeatCap() {
        GradePointCalculator points = new GradePointCalculator(scheme, "C");
        assertThat(points.effectiveGrade("A+", true)).isEqualTo("C");
        assertThat(points.effectiveGrade("C+", true)).isEqualTo("C");
        assertThat(points.effectiveGrade("C", true)).isEqualTo("C");
        assertThat(points.effectiveGrade("D", true)).isEqualTo("D");
        assertThat(points.effectiveGrade("A+", false)).isEqualTo("A+");
        assertThatThrownBy(() -> new GradePointCalculator(scheme, "MC")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void degreeClassBands() {
        DegreeClassBands bands = DegreeClassBands.defaults();
        assertThat(bands.classify(new BigDecimal("3.70"))).isEqualTo(DegreeClass.FIRST_CLASS);
        assertThat(bands.classify(new BigDecimal("3.69"))).isEqualTo(DegreeClass.SECOND_UPPER);
        assertThat(bands.classify(new BigDecimal("3.30"))).isEqualTo(DegreeClass.SECOND_UPPER);
        assertThat(bands.classify(new BigDecimal("3.29"))).isEqualTo(DegreeClass.SECOND_LOWER);
        assertThat(bands.classify(new BigDecimal("3.00"))).isEqualTo(DegreeClass.SECOND_LOWER);
        assertThat(bands.classify(new BigDecimal("2.99"))).isEqualTo(DegreeClass.GENERAL_PASS);
        assertThat(bands.classify(new BigDecimal("2.00"))).isEqualTo(DegreeClass.GENERAL_PASS);
        assertThat(bands.classify(new BigDecimal("1.99"))).isEqualTo(DegreeClass.FAIL);
        assertThat(bands.classify(null)).isNull();
    }
}
