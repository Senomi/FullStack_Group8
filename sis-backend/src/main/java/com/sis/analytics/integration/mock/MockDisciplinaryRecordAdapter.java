package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.DisciplinaryRecordPort;
import com.sis.analytics.integration.port.dto.DisciplinaryRecordInfo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Stand-in for Member 01's DisciplinaryService. */
@Component
@ConditionalOnProperty(name = "app.analytics.integration.member1", havingValue = "mock", matchIfMissing = true)
public class MockDisciplinaryRecordAdapter implements DisciplinaryRecordPort {

    private final MockDataset dataset;

    public MockDisciplinaryRecordAdapter(MockDataset dataset) {
        this.dataset = dataset;
    }

    @Override
    public List<DisciplinaryRecordInfo> findByStudentIds(Collection<Long> studentIds) {
        Set<Long> wanted = new HashSet<>(studentIds);
        return dataset.data().disciplinaryRecords().stream().filter(r -> wanted.contains(r.studentId())).toList();
    }
}
