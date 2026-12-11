package com.sis.analytics.integration;

import com.sis.analytics.calculation.model.DefaultGradingScheme;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.integration.mock.MockData;
import com.sis.analytics.integration.mock.MockDataFactory;
import com.sis.analytics.integration.mock.MockResult;
import com.sis.analytics.integration.port.dto.SemesterInfo;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.integration.port.dto.SubjectInfo;
import com.sis.analytics.testsupport.MockPorts;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** The stand-in data is consistent, and the mock results source shows PUBLISHED results only. */
class MockDataFactoryTest {

    private final MockData data = MockDataFactory.build();

    @Test
    void sameSeedGivesTheSameData() {
        assertThat(MockDataFactory.build()).isEqualTo(data);
    }

    @Test
    void everyResultPointsToAnExistingStudentSubjectAndSemesterWithAValidGrade() {
        Set<Long> students = data.students().stream().map(StudentInfo::id).collect(Collectors.toSet());
        Set<Long> subjects = data.subjects().stream().map(SubjectInfo::id).collect(Collectors.toSet());
        Set<Long> semesters = data.semesters().stream().map(SemesterInfo::id).collect(Collectors.toSet());
        GradingScheme scheme = DefaultGradingScheme.scheme();
        for (MockResult result : data.results()) {
            assertThat(students.contains(result.studentId())).isTrue();
            assertThat(subjects.contains(result.subjectId())).isTrue();
            assertThat(semesters.contains(result.semesterId())).isTrue();
            assertThat(scheme.isKnown(result.grade())).isTrue();
        }
        assertThat(data.subjects().stream().allMatch(s -> s.credits() > 0)).isTrue();
    }

    @Test
    void goldenStudentsExist() {
        Set<String> registrationNos = data.students().stream().map(StudentInfo::registrationNo).collect(Collectors.toSet());
        for (String golden : List.of("SC/2022/001", "SC/2022/005", "SC/2022/009", "SC/2022/010", "SC/2022/013",
                "SC/2023/001", "SC/2023/002", "SC/2023/021", "SC/2024/001", "SC/2025/001")) {
            assertThat(registrationNos.contains(golden)).isTrue();
        }
    }

    @Test
    void unpublishedAndFutureScheduledResultsAreHidden() {
        MockPorts ports = new MockPorts();
        long visible = data.results().stream().filter(r -> r.visibleAt(LocalDateTime.now())).count();
        assertThat(ports.results.findAll()).hasSize((int) visible);
        assertThat(visible).isLessThan(data.results().size());
        assertThat(data.results().stream().filter(r -> r.status() == MockResult.Status.APPROVED)
                .noneMatch(r -> r.visibleAt(LocalDateTime.now()))).isTrue();
    }

    @Test
    void workedExampleStudentMatchesSection9() {
        MockPorts ports = new MockPorts();
        Long id = ports.student("SC/2022/001").id();
        var performance = ports.calculators.performanceCalculator().calculate(id, ports.loader.forStudent(id));
        assertThat(performance.semesters().get(0).semester().gpa()).isEqualByComparingTo("3.45");
        assertThat(performance.semesters().get(1).semester().gpa()).isEqualByComparingTo("3.28");
        assertThat(performance.years().get(0).year().gpa()).isEqualByComparingTo("3.37");
    }

    @Test
    void newStudentHasNoPublishedResults() {
        MockPorts ports = new MockPorts();
        assertThat(ports.loader.forStudent(ports.student("SC/2025/001").id())).isEmpty();
    }
}
