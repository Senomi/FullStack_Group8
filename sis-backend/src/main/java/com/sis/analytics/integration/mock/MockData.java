package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.dto.AcademicYearInfo;
import com.sis.analytics.integration.port.dto.CourseInfo;
import com.sis.analytics.integration.port.dto.DisciplinaryRecordInfo;
import com.sis.analytics.integration.port.dto.RegisteredSubjectInfo;
import com.sis.analytics.integration.port.dto.RepeatApplicationInfo;
import com.sis.analytics.integration.port.dto.SemesterInfo;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.integration.port.dto.SubjectInfo;

import java.util.List;

/** The immutable demo data set built by {@link MockDataFactory}. */
public record MockData(
        List<CourseInfo> courses,
        List<AcademicYearInfo> academicYears,
        List<SemesterInfo> semesters,
        List<SubjectInfo> subjects,
        List<StudentInfo> students,
        List<MockUser> users,
        List<MockResult> results,
        List<RegisteredSubjectInfo> registrations,
        List<DisciplinaryRecordInfo> disciplinaryRecords,
        List<RepeatApplicationInfo> repeatApplications) {
}
