package com.sis.analytics.deanslist.service;

import com.sis.analytics.calculation.AttemptResolver;
import com.sis.analytics.calculation.GpaMath;
import com.sis.analytics.calculation.GradePointCalculator;
import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.deanslist.entity.ExclusionReason;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Dean's List rules for one student and one academic year (section 8.5). A student is listed
 * only when every rule passes; otherwise every failed rule is reported as a reason code.
 * <ol>
 *   <li>Year GPA (GPA subjects sat in that academic year) is at least the minimum (default 3.70).</li>
 *   <li>Every registered subject of that year has a published result (an MC counts as pending).</li>
 *   <li>No grade below the minimum grade (default C) in that year, and no repeat attempt.</li>
 *   <li>No MAJOR or SEVERE disciplinary record dated in that year.</li>
 *   <li>The student was ACTIVE for the year.</li>
 * </ol>
 * Pure logic, no Spring.
 */
public final class DeansListRuleEvaluator {

    /** Thresholds read from configuration. */
    public record Settings(BigDecimal minGpa, String minGrade) {
    }

    /**
     * Everything the rules need about one student.
     *
     * @param history                  all published attempts of the student (needed to spot repeats)
     * @param yearSemesterIds          semesters that belong to the academic year
     * @param registeredSubjectIds     subjects with a confirmed registration in those semesters
     * @param activeForYear            false for SUSPENDED or WITHDRAWN students
     * @param disciplinaryRecordInYear a MAJOR or SEVERE record is dated inside the year
     * @param approvedRepeatInYear     Member 02 has an approved repeat application sat in the year
     * @param studyYear                year of study in that academic year (1 to 4), 0 when unknown
     */
    public record Candidate(
            Long studentId,
            List<ResultAttempt> history,
            Set<Long> yearSemesterIds,
            Set<Long> registeredSubjectIds,
            boolean activeForYear,
            boolean disciplinaryRecordInYear,
            boolean approvedRepeatInYear,
            int studyYear) {
    }

    /** Result of the rules: listed when there are no reasons. */
    public record Evaluation(Long studentId, GpaFigure yearGpa, List<ExclusionReason> reasons, int studyYear) {
        public boolean listed() {
            return reasons.isEmpty();
        }
    }

    private final GradingScheme scheme;
    private final AttemptResolver resolver;
    private final GradePointCalculator points;
    private final BigDecimal minGpa;
    private final BigDecimal minGradePoint;

    public DeansListRuleEvaluator(GradePointCalculator points, Settings settings) {
        this.points = points;
        this.scheme = points.scheme();
        this.resolver = new AttemptResolver(points);
        this.minGpa = settings.minGpa();
        BigDecimal minGradePoints = scheme.pointsFor(settings.minGrade());
        if (minGradePoints == null) {
            throw new IllegalArgumentException("Dean's List minimum grade '" + settings.minGrade() + "' has no grade point");
        }
        this.minGradePoint = minGradePoints;
    }

    public Evaluation evaluate(Candidate candidate) {
        List<ResultAttempt> inYear = new ArrayList<>();
        for (ResultAttempt attempt : candidate.history()) {
            if (candidate.yearSemesterIds().contains(attempt.semesterId()) && scheme.isKnown(attempt.grade())) {
                inYear.add(attempt);
            }
        }

        Set<ExclusionReason> reasons = EnumSet.noneOf(ExclusionReason.class);
        if (!candidate.activeForYear()) {
            reasons.add(ExclusionReason.INACTIVE);
        }
        if (candidate.disciplinaryRecordInYear()) {
            reasons.add(ExclusionReason.DISCIPLINARY);
        }

        Set<Long> gradedSubjects = new HashSet<>();
        boolean medicalPending = false;
        boolean repeatAttempt = candidate.approvedRepeatInYear();
        boolean failedSubject = false;
        BigDecimal yearPoints = BigDecimal.ZERO;
        int yearCredits = 0;

        for (ResultAttempt attempt : inYear) {
            if (!scheme.hasPoints(attempt.grade())) {
                medicalPending = true;
                continue;
            }
            gradedSubjects.add(attempt.subjectId());
            boolean normalRepeat = resolver.isNormalRepeat(attempt, candidate.history());
            if (normalRepeat) {
                repeatAttempt = true;
            }
            if (scheme.pointsFor(attempt.grade()).compareTo(minGradePoint) < 0) {
                failedSubject = true;
            }
            if (attempt.gpaSubject() && scheme.countsInGpa(attempt.grade())) {
                String effective = points.effectiveGrade(attempt.grade(), normalRepeat);
                yearPoints = yearPoints.add(scheme.pointsFor(effective).multiply(BigDecimal.valueOf(attempt.credits())));
                yearCredits += attempt.credits();
            }
        }

        boolean missingResult = candidate.registeredSubjectIds().stream().anyMatch(id -> !gradedSubjects.contains(id));
        if (medicalPending || missingResult || inYear.isEmpty()) {
            reasons.add(ExclusionReason.INCOMPLETE_RESULTS);
        }
        if (repeatAttempt) {
            reasons.add(ExclusionReason.REPEAT_ATTEMPT);
        }
        if (failedSubject) {
            reasons.add(ExclusionReason.FAILED_SUBJECT);
        }
        GpaFigure yearGpa = GpaMath.figure(yearPoints, yearCredits);
        if (!yearGpa.hasCredits() || yearGpa.gpa().compareTo(minGpa) < 0) {
            reasons.add(ExclusionReason.LOW_GPA);
        }
        return new Evaluation(candidate.studentId(), yearGpa, new ArrayList<>(reasons), candidate.studyYear());
    }
}
