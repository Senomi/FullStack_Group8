package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.DefaultGradingScheme;
import com.sis.analytics.calculation.model.DegreeClassBands;
import com.sis.analytics.calculation.model.ResolvedSubject;
import com.sis.analytics.calculation.model.StudentPerformance;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.sis.analytics.calculation.model.SubjectStream.COMMON;
import static com.sis.analytics.calculation.model.SubjectStream.COMPUTER_SCIENCE;
import static com.sis.analytics.testsupport.Attempts.attempt;
import static com.sis.analytics.testsupport.Attempts.sat;
import static org.assertj.core.api.Assertions.assertThat;

/** Section 8.1: what counts toward GPA. */
class AttemptResolverTest {

    private final StudentPerformanceCalculator calculator = new StudentPerformanceCalculator(
            DefaultGradingScheme.scheme(), "C", DegreeClassBands.defaults());

    private ResolvedSubject only(StudentPerformance performance) {
        assertThat(performance.subjects()).hasSize(1);
        return performance.subjects().get(0);
    }

    @Test
    void normalRepeatIsCappedAtC() {
        ResolvedSubject subject = only(calculator.calculate(1L, List.of(
                sat(9, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, true, 2, "E"),
                sat(9, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, true, 4, "A"))));
        assertThat(subject.rawGrade()).isEqualTo("A");
        assertThat(subject.effectiveGrade()).isEqualTo("C");
        assertThat(subject.gradePoint()).isEqualByComparingTo("2.0");
        assertThat(subject.repeat()).isTrue();
        assertThat(subject.capped()).isTrue();
        assertThat(subject.attempts()).isEqualTo(2);
    }

    @Test
    void repeatBelowTheCapKeepsItsGrade() {
        ResolvedSubject subject = only(calculator.calculate(1L, List.of(
                sat(9, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, true, 2, "E"),
                sat(9, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, true, 4, "C-"))));
        assertThat(subject.effectiveGrade()).isEqualTo("C-");
        assertThat(subject.capped()).isFalse();
    }

    @Test
    void latestValidAttemptReplacesEarlierOnesSoTheSubjectCountsOnce() {
        StudentPerformance performance = calculator.calculate(1L, List.of(
                sat(9, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, true, 2, "D"),
                sat(9, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, true, 4, "E"),
                sat(9, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, true, 6, "C+")));
        assertThat(performance.overall().credits()).isEqualTo(2);
        assertThat(only(performance).effectiveGrade()).isEqualTo("C");
    }

    @Test
    void medicalResitIsAFirstAttemptWithoutCap() {
        ResolvedSubject subject = only(calculator.calculate(1L, List.of(
                sat(7, "ELE201", 3, 1, 2, COMMON, true, 2, "MC"),
                sat(7, "ELE201", 3, 1, 2, COMMON, true, 4, "A"))));
        assertThat(subject.effectiveGrade()).isEqualTo("A");
        assertThat(subject.medicalResit()).isTrue();
        assertThat(subject.repeat()).isFalse();
        assertThat(subject.countedInGpa()).isTrue();
    }

    @Test
    void medicalOnlyIsShownButNotCounted() {
        StudentPerformance performance = calculator.calculate(1L, List.of(
                attempt(1, "CSC101", 3, 1, 1, COMPUTER_SCIENCE, "A"),
                attempt(7, "ELE201", 3, 1, 2, COMMON, "MC")));
        assertThat(performance.subjects()).hasSize(2);
        assertThat(performance.overall().credits()).isEqualTo(3);
        assertThat(performance.overall().gpa()).isEqualByComparingTo("4.00");
    }

    @Test
    void absentCountsAsZeroAndAFailedAttempt() {
        StudentPerformance performance = calculator.calculate(1L, List.of(
                attempt(1, "CSC101", 3, 1, 1, COMPUTER_SCIENCE, "A"),
                attempt(3, "MAT101", 3, 1, 1, COMMON, "AB")));
        assertThat(performance.overall().gpa()).isEqualByComparingTo("2.00");
        ResolvedSubject absent = performance.subjects().stream()
                .filter(s -> s.subjectCode().equals("MAT101")).findFirst().orElseThrow();
        assertThat(absent.passed()).isFalse();
    }

    @Test
    void repeatAfterAbsentIsCapped() {
        ResolvedSubject subject = only(calculator.calculate(1L, List.of(
                sat(8, "MAT201", 3, 1, 2, COMMON, true, 2, "AB"),
                sat(8, "MAT201", 3, 1, 2, COMMON, true, 4, "B+"))));
        assertThat(subject.effectiveGrade()).isEqualTo("C");
    }

    @Test
    void nonGpaSubjectNeverMovesTheGpa() {
        StudentPerformance performance = calculator.calculate(1L, List.of(
                attempt(1, "CSC101", 3, 1, 1, COMPUTER_SCIENCE, "A+"),
                sat(5, "ENG101", 2, 1, 1, COMMON, false, 1, "E")));
        assertThat(performance.overall().gpa()).isEqualByComparingTo("4.00");
        assertThat(performance.overall().credits()).isEqualTo(3);
        assertThat(performance.creditsEarned()).isEqualTo(3);
    }

    @Test
    void roundingIsHalfUpOnTheFinalFigureOnly() {
        // (4.0*3 + 3.3*3 + 2.7*3) / 9 = 30.0 / 9 = 3.3333 -> 3.33; (3.7*2 + 3.0*1) / 3 = 10.4 / 3 = 3.4666 -> 3.47
        StudentPerformance first = calculator.calculate(1L, List.of(
                attempt(1, "A1", 3, 1, 1, COMMON, "A"),
                attempt(2, "A2", 3, 1, 1, COMMON, "B+"),
                attempt(3, "A3", 3, 1, 1, COMMON, "B-")));
        assertThat(first.overall().gpa()).isEqualByComparingTo("3.33");
        StudentPerformance second = calculator.calculate(1L, List.of(
                attempt(1, "B1", 2, 1, 1, COMMON, "A-"),
                attempt(2, "B2", 1, 1, 1, COMMON, "B")));
        assertThat(second.overall().gpa()).isEqualByComparingTo("3.47");
    }
}
