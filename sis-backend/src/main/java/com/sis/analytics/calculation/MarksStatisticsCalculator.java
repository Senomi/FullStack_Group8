package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.calculation.model.MarksStatistics;
import com.sis.analytics.calculation.model.ResultAttempt;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Pass rate, mean, median, highest and lowest marks over published results (section 8.3). */
public class MarksStatisticsCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final GradingScheme scheme;

    public MarksStatisticsCalculator(GradingScheme scheme) {
        this.scheme = scheme;
    }

    public MarksStatistics calculate(Collection<ResultAttempt> attempts) {
        long graded = 0;
        long passed = 0;
        List<BigDecimal> marks = new ArrayList<>();
        for (ResultAttempt attempt : attempts) {
            if (scheme.hasPoints(attempt.grade())) {
                graded++;
                if (scheme.isPassing(attempt.grade())) {
                    passed++;
                }
            }
            if (attempt.marks() != null) {
                marks.add(attempt.marks());
            }
        }
        BigDecimal passRate = graded == 0 ? null
                : BigDecimal.valueOf(passed).multiply(HUNDRED)
                .divide(BigDecimal.valueOf(graded), 2, RoundingMode.HALF_UP);

        if (marks.isEmpty()) {
            return new MarksStatistics(attempts.size(), graded, passed, passRate, 0, null, null, null, null);
        }
        marks.sort(null);
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal mark : marks) {
            sum = sum.add(mark);
        }
        BigDecimal mean = sum.divide(BigDecimal.valueOf(marks.size()), 2, RoundingMode.HALF_UP);
        int size = marks.size();
        BigDecimal median = size % 2 == 1
                ? marks.get(size / 2)
                : marks.get(size / 2 - 1).add(marks.get(size / 2)).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        return new MarksStatistics(attempts.size(), graded, passed, passRate, size,
                mean, median.setScale(2, RoundingMode.HALF_UP),
                marks.get(size - 1), marks.get(0));
    }
}
