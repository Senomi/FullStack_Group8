package com.university.sfis.result.upload.validation;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MarksValidator {

    private final BigDecimal maximumMark;
    private final int decimalPlaces;

    public MarksValidator(
            @Value("${app.results.maximum-mark}") BigDecimal maximumMark,
            @Value("${app.results.decimal-places}") int decimalPlaces) {
        this.maximumMark = maximumMark;
        this.decimalPlaces = decimalPlaces;
    }

    public String validate(BigDecimal marks) {
        if (marks == null) {
            return "Marks are required";
        }
        if (marks.signum() < 0 || marks.compareTo(maximumMark) > 0) {
            return "Marks must be between 0 and " + maximumMark.stripTrailingZeros().toPlainString();
        }
        if (marks.stripTrailingZeros().scale() > decimalPlaces) {
            return "Marks may have at most " + decimalPlaces + " decimal places";
        }
        return null;
    }
}
