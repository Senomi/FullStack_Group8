package com.university.sfis.result.upload.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResultUploadValidationTest {

    private final MarksValidator marksValidator =
            new MarksValidator(new BigDecimal("100"), 2);
    private final RegistrationNumberValidator registrationNumberValidator =
            new RegistrationNumberValidator();
    private final DuplicateEntryValidator duplicateEntryValidator =
            new DuplicateEntryValidator();

    @Test
    void acceptsMarkAtConfiguredBoundariesAndRejectsOutOfRangeOrExcessPrecision() {
        assertThat(marksValidator.validate(new BigDecimal("0"))).isNull();
        assertThat(marksValidator.validate(new BigDecimal("100.00"))).isNull();
        assertThat(marksValidator.validate(new BigDecimal("-0.01"))).isNotNull();
        assertThat(marksValidator.validate(new BigDecimal("100.01"))).isNotNull();
        assertThat(marksValidator.validate(new BigDecimal("85.123"))).isNotNull();
    }

    @Test
    void acceptsRegistrationNumbersWithLeadingZerosAndSeparators() {
        assertThat(registrationNumberValidator.isValid(" SC/2023/001 ")).isTrue();
        assertThat(registrationNumberValidator.isValid("0001")).isTrue();
        assertThat(registrationNumberValidator.isValid("")).isFalse();
        assertThat(registrationNumberValidator.isValid("SC 2023 001")).isFalse();
    }

    @Test
    void detectsDuplicatesWithoutCaseOrWhitespaceDifferences() {
        assertThat(duplicateEntryValidator.findDuplicates(
                List.of("SC/2023/001", "sc/2023/001 ", "SC/2023/002")))
                .containsExactly("SC/2023/001");
    }
}
