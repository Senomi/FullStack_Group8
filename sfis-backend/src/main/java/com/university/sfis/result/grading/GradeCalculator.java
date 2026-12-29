package com.university.sfis.result.grading;

import com.university.sfis.exception.BusinessRuleException;
import com.university.sfis.result.integration.GradeResult;
import com.university.sfis.result.integration.GradeScaleProvider;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GradeCalculator {

    private final ObjectProvider<GradeScaleProvider> gradeScaleProvider;

    public GradeResult calculate(Long courseId, String academicYear, BigDecimal marks) {
        GradeScaleProvider provider = gradeScaleProvider.getIfAvailable();
        if (provider == null) {
            throw new BusinessRuleException(
                    "The authoritative grading-scale integration is not configured");
        }
        GradeResult result = provider.calculate(courseId, academicYear, marks)
                .orElseThrow(() -> new BusinessRuleException(
                        "No active grading scale applies to this examination"));
        if (result.grade() == null || result.grade().isBlank() || result.scaleId() == null) {
            throw new BusinessRuleException("The grading-scale integration returned incomplete grade data");
        }
        return result;
    }
}
