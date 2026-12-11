package com.sis.analytics.testsupport;

import com.sis.analytics.calculation.model.DefaultGradingScheme;
import com.sis.analytics.calculation.model.GradeBand;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.integration.mock.MockAcademicCatalogAdapter;
import com.sis.analytics.integration.mock.MockDataset;
import com.sis.analytics.integration.mock.MockDisciplinaryRecordAdapter;
import com.sis.analytics.integration.mock.MockNotificationAdapter;
import com.sis.analytics.integration.mock.MockPublishedResultAdapter;
import com.sis.analytics.integration.mock.MockRegistrationAdapter;
import com.sis.analytics.integration.mock.MockRepeatApplicationAdapter;
import com.sis.analytics.integration.mock.MockStudentDirectoryAdapter;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.lookup.service.GradingScaleService;
import com.sis.analytics.student.service.ResultAttemptLoader;
import com.sis.analytics.support.config.AnalyticsCalculators;
import com.sis.analytics.support.config.AnalyticsProperties;
import org.springframework.mock.env.MockEnvironment;

import java.math.BigDecimal;
import java.util.List;

/** The mock adapters wired together without Spring, for service tests. */
public final class MockPorts {

    public final MockDataset dataset = new MockDataset(new MockEnvironment());
    public final MockStudentDirectoryAdapter students = new MockStudentDirectoryAdapter(dataset);
    public final MockDisciplinaryRecordAdapter disciplinary = new MockDisciplinaryRecordAdapter(dataset);
    public final MockNotificationAdapter notifications = new MockNotificationAdapter();
    public final MockAcademicCatalogAdapter catalog = new MockAcademicCatalogAdapter(dataset);
    public final MockRegistrationAdapter registrations = new MockRegistrationAdapter(dataset);
    public final MockRepeatApplicationAdapter repeats = new MockRepeatApplicationAdapter(dataset);
    public final MockPublishedResultAdapter results = new MockPublishedResultAdapter(dataset);
    public final ResultAttemptLoader loader = new ResultAttemptLoader(results, catalog);
    public final AnalyticsProperties properties = new AnalyticsProperties();
    public final AnalyticsCalculators calculators = new AnalyticsCalculators(new DefaultScale(), properties);

    public StudentInfo student(String registrationNo) {
        return dataset.data().students().stream()
                .filter(s -> s.registrationNo().equals(registrationNo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No mock student " + registrationNo));
    }

    public String registrationNo(Long studentId) {
        return students.findById(studentId).map(StudentInfo::registrationNo).orElse(null);
    }

    /** The section 7.4 scale, as the grading_scale table would hold it. */
    public static final class DefaultScale implements GradingScaleService {

        @Override
        public GradingScheme currentScheme() {
            return DefaultGradingScheme.scheme();
        }

        @Override
        public List<GradeBand> getScale() {
            return currentScheme().bands();
        }

        @Override
        public GradeBand gradeForMarks(int totalMarks) {
            return currentScheme().forMarks(totalMarks).orElseThrow();
        }

        @Override
        public BigDecimal gradePointFor(String grade) {
            return currentScheme().pointsFor(grade);
        }
    }
}
