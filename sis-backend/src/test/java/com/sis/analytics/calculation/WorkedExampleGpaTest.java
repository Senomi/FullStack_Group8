package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.DefaultGradingScheme;
import com.sis.analytics.calculation.model.DegreeClass;
import com.sis.analytics.calculation.model.DegreeClassBands;
import com.sis.analytics.calculation.model.GradeCount;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.calculation.model.StudentPerformance;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static com.sis.analytics.calculation.model.SubjectStream.COMMON;
import static com.sis.analytics.calculation.model.SubjectStream.COMPUTER_SCIENCE;
import static com.sis.analytics.calculation.model.SubjectStream.ELECTRONICS;
import static com.sis.analytics.testsupport.Attempts.attempt;
import static org.assertj.core.api.Assertions.assertThat;

/** Section 9 of the business-logic guide: the reference test case for the GPA code. */
class WorkedExampleGpaTest {

    private final StudentPerformanceCalculator calculator = new StudentPerformanceCalculator(
            DefaultGradingScheme.scheme(), "C", DegreeClassBands.defaults());

    private static List<ResultAttempt> workedExample() {
        return List.of(
                attempt(1, "CSC101", 3, 1, 1, COMPUTER_SCIENCE, "A"),
                attempt(2, "ELE101", 3, 1, 1, ELECTRONICS, "B+"),
                attempt(3, "MAT101", 3, 1, 1, COMMON, "B-"),
                attempt(4, "CSC102", 2, 1, 1, COMPUTER_SCIENCE, "A+"),
                attempt(5, "CSC201", 3, 1, 2, COMPUTER_SCIENCE, "A"),
                attempt(6, "ELE201", 3, 1, 2, ELECTRONICS, "B"),
                attempt(7, "MAT201", 3, 1, 2, COMMON, "A-"),
                attempt(8, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, "C"));
    }

    @Test
    void semesterGpas() {
        StudentPerformance performance = calculator.calculate(1L, workedExample());
        assertThat(performance.semesters()).hasSize(2);
        assertThat(performance.semesters().get(0).semester().gpa()).isEqualByComparingTo("3.45");
        assertThat(performance.semesters().get(0).semester().gradePoints()).isEqualByComparingTo("38.0");
        assertThat(performance.semesters().get(0).semester().credits()).isEqualTo(11);
        assertThat(performance.semesters().get(1).semester().gpa()).isEqualByComparingTo("3.28");
        assertThat(performance.semesters().get(1).semester().gradePoints()).isEqualByComparingTo("36.1");
    }

    @Test
    void yearGpaAndCgpa() {
        StudentPerformance performance = calculator.calculate(1L, workedExample());
        assertThat(performance.years().get(0).year().gpa()).isEqualByComparingTo("3.37");
        assertThat(performance.overall().gpa()).isEqualByComparingTo("3.37");
        assertThat(performance.overall().credits()).isEqualTo(22);
        assertThat(performance.overall().gradePoints()).isEqualByComparingTo("74.1");
        assertThat(performance.semesters().get(1).cumulative().gpa()).isEqualByComparingTo("3.37");
    }

    @Test
    void streamGpas() {
        StudentPerformance performance = calculator.calculate(1L, workedExample());
        assertThat(performance.computerScience().figure().gpa()).isEqualByComparingTo("3.60");
        assertThat(performance.computerScience().figure().credits()).isEqualTo(10);
        assertThat(performance.electronics().figure().gpa()).isEqualByComparingTo("3.15");
        assertThat(performance.electronics().figure().credits()).isEqualTo(6);
    }

    @Test
    void degreeClassIsSecondUpper() {
        assertThat(calculator.calculate(1L, workedExample()).degreeClass()).isEqualTo(DegreeClass.SECOND_UPPER);
    }

    @Test
    void gradeDistribution() {
        String distribution = calculator.calculate(1L, workedExample()).gradeDistribution().stream()
                .filter(count -> count.count() > 0)
                .map(GradeCount::grade)
                .collect(Collectors.joining(","));
        assertThat(distribution).isEqualTo("A+,A,A-,B+,B,B-,C");
        long totalA = calculator.calculate(1L, workedExample()).gradeDistribution().stream()
                .filter(count -> count.grade().equals("A")).mapToLong(GradeCount::count).sum();
        assertThat(totalA).isEqualTo(2L);
    }
}
