package com.sis.analytics.integration.port;

import com.sis.analytics.integration.port.dto.AcademicYearInfo;
import com.sis.analytics.integration.port.dto.CourseInfo;
import com.sis.analytics.integration.port.dto.SemesterInfo;
import com.sis.analytics.integration.port.dto.SubjectInfo;

import java.util.List;
import java.util.Optional;

/**
 * Academic calendar, subjects and courses (Member 02: AcademicYearService, SemesterService,
 * SubjectService, CourseService). Read-only.
 */
public interface AcademicCatalogPort {

    List<AcademicYearInfo> findAcademicYears();

    Optional<AcademicYearInfo> findAcademicYear(Long academicYearId);

    List<SemesterInfo> findSemesters();

    List<SubjectInfo> findSubjects();

    Optional<SubjectInfo> findSubjectByCode(String subjectCode);

    List<CourseInfo> findCourses();

    default Optional<CourseInfo> findCourse(Long courseId) {
        if (courseId == null) {
            return Optional.empty();
        }
        return findCourses().stream().filter(course -> courseId.equals(course.id())).findFirst();
    }

    default List<SemesterInfo> findSemestersOfYear(Long academicYearId) {
        return findSemesters().stream()
                .filter(semester -> academicYearId.equals(semester.academicYearId()))
                .toList();
    }

    /** The year flagged as current, if any. */
    default Optional<AcademicYearInfo> findCurrentAcademicYear() {
        return findAcademicYears().stream().filter(AcademicYearInfo::current).findFirst();
    }
}
