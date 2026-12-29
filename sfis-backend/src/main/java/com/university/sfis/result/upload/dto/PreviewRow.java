package com.university.sfis.result.upload.dto;

import com.university.sfis.result.upload.entity.ValidationStatus;
import java.math.BigDecimal;
import java.util.List;

public record PreviewRow(
        int excelRowNumber,
        String registrationNumber,
        String studentName,
        BigDecimal marks,
        String grade,
        BigDecimal gradePoint,
        ValidationStatus status,
        List<String> messages) {
}
