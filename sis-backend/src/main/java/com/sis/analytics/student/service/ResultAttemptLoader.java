package com.sis.analytics.student.service;

import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.integration.port.AcademicCatalogPort;
import com.sis.analytics.integration.port.PublishedResultPort;
import com.sis.analytics.integration.port.dto.AcademicYearInfo;
import com.sis.analytics.integration.port.dto.PublishedResultInfo;
import com.sis.analytics.integration.port.dto.SemesterInfo;
import com.sis.analytics.integration.port.dto.SubjectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads PUBLISHED results (Member 03) and joins them with subjects and semesters (Member 02),
 * through Member 04's ports only. Every analytics feature starts from here.
 */
@Component
public class ResultAttemptLoader {

    private static final Logger log = LoggerFactory.getLogger(ResultAttemptLoader.class);

    private final PublishedResultPort results;
    private final AcademicCatalogPort catalog;

    public ResultAttemptLoader(PublishedResultPort results, AcademicCatalogPort catalog) {
        this.results = results;
        this.catalog = catalog;
    }

    public List<ResultAttempt> forStudent(Long studentId) {
        return toAttempts(results.findByStudentId(studentId), null);
    }

    /** Attempts grouped by student id; students without results are absent from the map. */
    public Map<Long, List<ResultAttempt>> forStudents(Collection<Long> studentIds, LocalDateTime publishedUpTo) {
        Map<Long, List<ResultAttempt>> byStudent = new LinkedHashMap<>();
        if (studentIds.isEmpty()) {
            return byStudent;
        }
        for (ResultAttempt attempt : toAttempts(results.findByStudentIds(studentIds), publishedUpTo)) {
            byStudent.computeIfAbsent(attempt.studentId(), id -> new ArrayList<>()).add(attempt);
        }
        return byStudent;
    }

    public List<ResultAttempt> forSubject(Long subjectId) {
        return toAttempts(results.findBySubjectId(subjectId), null);
    }

    public List<ResultAttempt> all() {
        return toAttempts(results.findAll(), null);
    }

    /**
     * Joins result rows with catalog data. Rows whose subject or semester is unknown are skipped
     * with a warning. {@code publishedUpTo}, when given, keeps only results published by then.
     */
    public List<ResultAttempt> toAttempts(List<PublishedResultInfo> rows, LocalDateTime publishedUpTo) {
        Map<Long, SubjectInfo> subjects = new HashMap<>();
        for (SubjectInfo subject : catalog.findSubjects()) {
            subjects.put(subject.id(), subject);
        }
        Map<Long, SemesterInfo> semesters = new HashMap<>();
        for (SemesterInfo semester : catalog.findSemesters()) {
            semesters.put(semester.id(), semester);
        }
        Map<Long, AcademicYearInfo> years = new HashMap<>();
        for (AcademicYearInfo year : catalog.findAcademicYears()) {
            years.put(year.id(), year);
        }

        List<ResultAttempt> attempts = new ArrayList<>(rows.size());
        int skipped = 0;
        for (PublishedResultInfo row : rows) {
            if (publishedUpTo != null && row.publishedAt() != null && row.publishedAt().isAfter(publishedUpTo)) {
                continue;
            }
            SubjectInfo subject = subjects.get(row.subjectId());
            SemesterInfo semester = semesters.get(row.semesterId());
            if (subject == null || semester == null) {
                skipped++;
                continue;
            }
            AcademicYearInfo year = years.get(semester.academicYearId());
            long chronology = year != null && year.startDate() != null
                    ? year.startDate().toEpochDay() * 10 + semester.number()
                    : semester.id();
            attempts.add(new ResultAttempt(row.resultId(), row.studentId(), subject.id(), subject.code(),
                    subject.name(), subject.credits(), subject.level(), subject.semesterNo(), subject.stream(),
                    subject.gpaSubject(), semester.id(), semester.academicYearId(), chronology,
                    row.grade(), row.totalMarks(), row.publishedAt()));
        }
        if (skipped > 0) {
            log.warn("M4 analytics: skipped {} published result(s) whose subject or semester is unknown", skipped);
        }
        return attempts;
    }
}
