package com.sis.result.upload.entity;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResultUploadRow {
    private Integer rowNumber;
    private Long studentId;
    private String registrationNo;
    private String studentName;
    private String attendanceStatus;
    private BigDecimal continuousAssessment;
    private BigDecimal finalExam;
    private BigDecimal totalMarks;
    private String grade;
    private BigDecimal gradePoint;

}
