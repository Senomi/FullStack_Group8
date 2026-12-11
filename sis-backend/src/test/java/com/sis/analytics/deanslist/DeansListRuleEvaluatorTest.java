package com.sis.analytics.deanslist;

import com.sis.analytics.calculation.GradePointCalculator;
import com.sis.analytics.calculation.model.DefaultGradingScheme;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.deanslist.entity.ExclusionReason;
import com.sis.analytics.deanslist.service.DeansListRuleEvaluator;
import com.sis.analytics.deanslist.service.DeansListRuleEvaluator.Candidate;
import com.sis.analytics.deanslist.service.DeansListRuleEvaluator.Evaluation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.sis.analytics.calculation.model.SubjectStream.COMMON;
import static com.sis.analytics.calculation.model.SubjectStream.COMPUTER_SCIENCE;
import static com.sis.analytics.calculation.model.SubjectStream.ELECTRONICS;
import static com.sis.analytics.testsupport.Attempts.attempt;
import static com.sis.analytics.testsupport.Attempts.sat;
import static org.assertj.core.api.Assertions.assertThat;

/** Section 8.5 rules, including the acceptance scenarios of section 12.8. */
class DeansListRuleEvaluatorTest {

    /** Year 1 = semesters 1 and 2. */
    private static final Set<Long> YEAR_ONE = Set.of(1L, 2L);

    private final DeansListRuleEvaluator evaluator = new DeansListRuleEvaluator(
            new GradePointCalculator(DefaultGradingScheme.scheme(), "C"),
            new DeansListRuleEvaluator.Settings(new BigDecimal("3.70"), "C"));

    /** Eight subjects, 22 credits, all with the given grades in order. */
    private static List<ResultAttempt> yearOne(String... grades) {
        return new ArrayList<>(List.of(
                attempt(1, "CSC101", 3, 1, 1, COMPUTER_SCIENCE, grades[0]),
                attempt(2, "ELE101", 3, 1, 1, ELECTRONICS, grades[1]),
                attempt(3, "MAT101", 3, 1, 1, COMMON, grades[2]),
                attempt(4, "CSC102", 2, 1, 1, COMPUTER_SCIENCE, grades[3]),
                attempt(5, "CSC201", 3, 1, 2, COMPUTER_SCIENCE, grades[4]),
                attempt(6, "ELE201", 3, 1, 2, ELECTRONICS, grades[5]),
                attempt(7, "MAT201", 3, 1, 2, COMMON, grades[6]),
                attempt(8, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, grades[7])));
    }

    private static Set<Long> allRegistered() {
        return Set.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L);
    }

    private Evaluation evaluate(List<ResultAttempt> history, boolean active, boolean disciplinary, boolean repeatApp) {
        return evaluator.evaluate(new Candidate(1L, history, YEAR_ONE, allRegistered(), active, disciplinary, repeatApp, 1));
    }

    @Test
    void cleanStudentAboveTheThresholdIsListed() {
        Evaluation evaluation = evaluate(yearOne("A", "A", "A+", "A", "A", "A-", "A", "A"), true, false, false);
        assertThat(evaluation.listed()).isTrue();
        assertThat(evaluation.reasons()).isEmpty();
    }

    @Test
    void workedExampleIsExcludedForLowGpaOnly() {
        Evaluation evaluation = evaluate(yearOne("A", "B+", "B-", "A+", "A", "B", "A-", "C"), true, false, false);
        assertThat(evaluation.yearGpa().gpa()).isEqualByComparingTo("3.37");
        assertThat(evaluation.reasons()).containsExactly(ExclusionReason.LOW_GPA);
    }

    @Test
    void gpa380WithAMajorDisciplinaryRecordIsExcludedForDisciplinary() {
        // 44.0 + 39.6 = 83.6 over 22 credits = 3.80
        Evaluation evaluation = evaluate(yearOne("A", "A", "A", "A", "A", "A", "B", "B+"), true, true, false);
        assertThat(evaluation.yearGpa().gpa()).isEqualByComparingTo("3.80");
        assertThat(evaluation.reasons()).containsExactly(ExclusionReason.DISCIPLINARY);
    }

    @Test
    void exactly370IsListedAndJustBelowIsNot() {
        Evaluation boundary = evaluate(yearOne("A-", "A-", "A-", "A-", "A-", "A-", "A-", "A-"), true, false, false);
        assertThat(boundary.yearGpa().gpa()).isEqualByComparingTo("3.70");
        assertThat(boundary.listed()).isTrue();

        Evaluation below = evaluate(yearOne("A-", "A-", "A-", "A-", "A-", "A-", "A-", "B+"), true, false, false);
        assertThat(below.yearGpa().gpa()).isEqualByComparingTo("3.66");
        assertThat(below.reasons()).containsExactly(ExclusionReason.LOW_GPA);
    }

    @Test
    void gradeBelowCExcludesEvenWithHighGpa() {
        Evaluation evaluation = evaluate(yearOne("A+", "A+", "A+", "C-", "A+", "A+", "A+", "A+"), true, false, false);
        assertThat(evaluation.yearGpa().gpa()).isEqualByComparingTo("3.79");
        assertThat(evaluation.reasons()).containsExactly(ExclusionReason.FAILED_SUBJECT);
    }

    @Test
    void repeatAttemptInTheYearExcludes() {
        List<ResultAttempt> history = yearOne("A", "A", "A", "A", "A", "A", "A", "A");
        // An earlier failed sitting of CSC202 (semester 0 = the year before) makes this year's one a repeat.
        history.add(0, sat(8, "CSC202", 2, 1, 2, COMPUTER_SCIENCE, true, 0, "E"));
        Evaluation evaluation = evaluate(history, true, false, false);
        assertThat(evaluation.reasons()).containsExactly(ExclusionReason.REPEAT_ATTEMPT);
    }

    @Test
    void approvedRepeatApplicationInTheYearExcludes() {
        Evaluation evaluation = evaluate(yearOne("A", "A", "A", "A", "A", "A", "A", "A"), true, false, true);
        assertThat(evaluation.reasons()).containsExactly(ExclusionReason.REPEAT_ATTEMPT);
    }

    @Test
    void pendingMedicalOrMissingResultIsIncomplete() {
        List<ResultAttempt> withMedical = yearOne("A", "A", "A", "A", "A", "A", "A", "MC");
        assertThat(evaluate(withMedical, true, false, false).reasons()).contains(ExclusionReason.INCOMPLETE_RESULTS);

        List<ResultAttempt> missingOne = yearOne("A", "A", "A", "A", "A", "A", "A", "A");
        missingOne.remove(missingOne.size() - 1);
        assertThat(evaluate(missingOne, true, false, false).reasons()).containsExactly(ExclusionReason.INCOMPLETE_RESULTS);
    }

    @Test
    void inactiveStudentIsExcluded() {
        Evaluation evaluation = evaluate(yearOne("A", "A", "A", "A", "A", "A", "A", "A"), false, false, false);
        assertThat(evaluation.reasons()).containsExactly(ExclusionReason.INACTIVE);
    }

    @Test
    void everyFailedRuleIsReportedInOrder() {
        // C- fails the "no grade below C" rule while the year GPA stays above 3.70 (75.4 / 20 = 3.77).
        Evaluation evaluation = evaluate(yearOne("A", "A", "A", "C-", "A", "A", "A", "MC"), false, true, true);
        assertThat(evaluation.yearGpa().gpa()).isEqualByComparingTo("3.77");
        assertThat(evaluation.reasons()).containsExactly(ExclusionReason.INACTIVE, ExclusionReason.DISCIPLINARY,
                ExclusionReason.INCOMPLETE_RESULTS, ExclusionReason.REPEAT_ATTEMPT, ExclusionReason.FAILED_SUBJECT);
    }
}
