package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.calculation.model.ResolvedSubject;
import com.sis.analytics.calculation.model.ResultAttempt;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Applies section 8.1 to a student's published attempts and returns one counted line per subject.
 * <ul>
 *   <li>MC sittings are not real attempts; a subject with only MC sittings stays MC (no GPA).</li>
 *   <li>The latest real attempt (AB included) replaces earlier ones, so a subject counts once.</li>
 *   <li>An attempt after an earlier real attempt is a normal repeat and is capped (default C).</li>
 *   <li>An attempt whose earlier sittings were all MC is a medical re-sit: a first attempt, no cap.</li>
 *   <li>Only subjects flagged isGpaSubject, with a grade that counts, feed the GPA.</li>
 * </ul>
 * Attempts are ordered by sitting semester, then publication time, then result id.
 */
public class AttemptResolver {

    /** Chronological order of sittings. */
    public static final Comparator<ResultAttempt> CHRONOLOGICAL = Comparator
            .comparingLong(ResultAttempt::chronology)
            .thenComparing(ResultAttempt::publishedAt, Comparator.nullsFirst(Comparator.<LocalDateTime>naturalOrder()))
            .thenComparing(ResultAttempt::resultId, Comparator.nullsFirst(Comparator.<Long>naturalOrder()));

    private final GradingScheme scheme;
    private final GradePointCalculator points;

    public AttemptResolver(GradePointCalculator points) {
        this.points = points;
        this.scheme = points.scheme();
    }

    /** Resolves all subjects of one student, ordered by level, semester and subject code. */
    public List<ResolvedSubject> resolve(Collection<ResultAttempt> attempts) {
        Map<Long, List<ResultAttempt>> bySubject = new LinkedHashMap<>();
        for (ResultAttempt attempt : attempts) {
            if (!scheme.isKnown(attempt.grade())) {
                continue; // unknown grade codes are ignored rather than guessed
            }
            bySubject.computeIfAbsent(attempt.subjectId(), id -> new ArrayList<>()).add(attempt);
        }
        List<ResolvedSubject> resolved = new ArrayList<>();
        for (List<ResultAttempt> sittings : bySubject.values()) {
            resolved.add(resolveSubject(sittings));
        }
        resolved.sort(Comparator.comparingInt(ResolvedSubject::level)
                .thenComparingInt(ResolvedSubject::semesterNo)
                .thenComparing(ResolvedSubject::subjectCode, Comparator.nullsLast(Comparator.<String>naturalOrder())));
        return resolved;
    }

    private ResolvedSubject resolveSubject(List<ResultAttempt> sittings) {
        List<ResultAttempt> ordered = new ArrayList<>(sittings);
        ordered.sort(CHRONOLOGICAL);

        int countedIndex = -1;
        for (int i = ordered.size() - 1; i >= 0; i--) {
            if (scheme.hasPoints(ordered.get(i).grade())) {
                countedIndex = i;
                break;
            }
        }

        if (countedIndex < 0) {
            // Only MC sittings so far: shown on the transcript, never counted.
            ResultAttempt last = ordered.get(ordered.size() - 1);
            String grade = GradingScheme.normalise(last.grade());
            return new ResolvedSubject(last.subjectId(), last.subjectCode(), last.subjectName(), last.credits(),
                    last.level(), last.semesterNo(), last.stream(), last.gpaSubject(),
                    grade, grade, null, false, false, false, false, false,
                    ordered.size(), last.marks(), last.semesterId(), last.academicYearId());
        }

        ResultAttempt counted = ordered.get(countedIndex);
        boolean earlierRealAttempt = false;
        boolean earlierMedical = false;
        for (int i = 0; i < countedIndex; i++) {
            if (scheme.hasPoints(ordered.get(i).grade())) {
                earlierRealAttempt = true;
            } else {
                earlierMedical = true;
            }
        }
        boolean repeat = earlierRealAttempt;
        boolean medicalResit = !earlierRealAttempt && earlierMedical;

        String rawGrade = GradingScheme.normalise(counted.grade());
        String effectiveGrade = points.effectiveGrade(rawGrade, repeat);
        BigDecimal gradePoint = scheme.pointsFor(effectiveGrade);
        boolean countedInGpa = counted.gpaSubject() && scheme.countsInGpa(effectiveGrade) && gradePoint != null;

        return new ResolvedSubject(counted.subjectId(), counted.subjectCode(), counted.subjectName(), counted.credits(),
                counted.level(), counted.semesterNo(), counted.stream(), counted.gpaSubject(),
                rawGrade, effectiveGrade, gradePoint, countedInGpa, scheme.isPassing(effectiveGrade),
                repeat, !effectiveGrade.equals(rawGrade), medicalResit,
                ordered.size(), counted.marks(), counted.semesterId(), counted.academicYearId());
    }

    /**
     * True when {@code attempt} is a normal repeat: the student already had a real (non-MC)
     * attempt at the same subject in an earlier sitting. Used by the Dean's List rules.
     */
    public boolean isNormalRepeat(ResultAttempt attempt, Collection<ResultAttempt> history) {
        for (ResultAttempt other : history) {
            if (other == attempt || !other.subjectId().equals(attempt.subjectId())) {
                continue;
            }
            if (CHRONOLOGICAL.compare(other, attempt) < 0 && scheme.hasPoints(other.grade())) {
                return true;
            }
        }
        return false;
    }
}
