package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.StudentDirectoryPort;
import com.sis.analytics.integration.port.dto.StudentInfo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Stand-in for Member 01's StudentService. */
@Component
@ConditionalOnProperty(name = "app.analytics.integration.member1", havingValue = "mock", matchIfMissing = true)
public class MockStudentDirectoryAdapter implements StudentDirectoryPort {

    private final MockDataset dataset;

    public MockStudentDirectoryAdapter(MockDataset dataset) {
        this.dataset = dataset;
    }

    @Override
    public Optional<StudentInfo> findById(Long studentId) {
        return dataset.data().students().stream().filter(s -> s.id().equals(studentId)).findFirst();
    }

    @Override
    public List<StudentInfo> findByIds(Collection<Long> studentIds) {
        Set<Long> wanted = new HashSet<>(studentIds);
        return dataset.data().students().stream().filter(s -> wanted.contains(s.id())).toList();
    }

    @Override
    public List<StudentInfo> findByIntakeYear(int intakeYear) {
        return dataset.data().students().stream()
                .filter(s -> Objects.equals(s.intakeYear(), intakeYear))
                .toList();
    }

    @Override
    public List<StudentInfo> findAll() {
        return dataset.data().students();
    }
}
