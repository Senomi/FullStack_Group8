package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.AcademicCatalogPort;
import com.sis.analytics.integration.port.dto.AcademicYearInfo;
import com.sis.analytics.integration.port.dto.CourseInfo;
import com.sis.analytics.integration.port.dto.SemesterInfo;
import com.sis.analytics.integration.port.dto.SubjectInfo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Stand-in for Member 02's academic year, semester, subject and course services. */
@Component
@ConditionalOnProperty(name = "app.analytics.integration.member2", havingValue = "mock", matchIfMissing = true)
public class MockAcademicCatalogAdapter implements AcademicCatalogPort {

    private final MockDataset dataset;

    public MockAcademicCatalogAdapter(MockDataset dataset) {
        this.dataset = dataset;
    }

    @Override
    public List<AcademicYearInfo> findAcademicYears() {
        return dataset.data().academicYears();
    }

    @Override
    public Optional<AcademicYearInfo> findAcademicYear(Long academicYearId) {
        return dataset.data().academicYears().stream().filter(y -> y.id().equals(academicYearId)).findFirst();
    }

    @Override
    public List<SemesterInfo> findSemesters() {
        return dataset.data().semesters();
    }

    @Override
    public List<SubjectInfo> findSubjects() {
        return dataset.data().subjects();
    }

    @Override
    public Optional<SubjectInfo> findSubjectByCode(String subjectCode) {
        return dataset.data().subjects().stream()
                .filter(s -> s.code().equalsIgnoreCase(subjectCode.trim()))
                .findFirst();
    }

    @Override
    public List<CourseInfo> findCourses() {
        return dataset.data().courses();
    }
}
