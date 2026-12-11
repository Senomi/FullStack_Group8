package com.sis.analytics.support.config;

import com.sis.analytics.calculation.GradePointCalculator;
import com.sis.analytics.calculation.MarksStatisticsCalculator;
import com.sis.analytics.calculation.StudentPerformanceCalculator;
import com.sis.analytics.calculation.model.DegreeClassBands;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.lookup.service.GradingScaleService;
import org.springframework.stereotype.Component;

/**
 * Builds the pure calculators from the current grading scale and configuration, so every
 * feature uses the same rules. Cheap to call; build once per request or job.
 */
@Component
public class AnalyticsCalculators {

    private final GradingScaleService gradingScaleService;
    private final AnalyticsProperties properties;

    public AnalyticsCalculators(GradingScaleService gradingScaleService, AnalyticsProperties properties) {
        this.gradingScaleService = gradingScaleService;
        this.properties = properties;
    }

    public GradingScheme scheme() {
        return gradingScaleService.currentScheme();
    }

    public DegreeClassBands degreeClassBands() {
        AnalyticsProperties.DegreeClass bands = properties.getDegreeClass();
        return new DegreeClassBands(bands.getFirstClass(), bands.getSecondUpper(),
                bands.getSecondLower(), bands.getGeneralPass());
    }

    public StudentPerformanceCalculator performanceCalculator() {
        return performanceCalculator(scheme());
    }

    public StudentPerformanceCalculator performanceCalculator(GradingScheme scheme) {
        return new StudentPerformanceCalculator(scheme, properties.getRepeat().getGradeCap(), degreeClassBands());
    }

    public GradePointCalculator gradePointCalculator(GradingScheme scheme) {
        return new GradePointCalculator(scheme, properties.getRepeat().getGradeCap());
    }

    public MarksStatisticsCalculator marksStatistics(GradingScheme scheme) {
        return new MarksStatisticsCalculator(scheme);
    }

    public AnalyticsProperties properties() {
        return properties;
    }
}
