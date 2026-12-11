package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.RepeatApplicationPort;
import com.sis.analytics.integration.port.dto.RepeatApplicationInfo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Stand-in for Member 02's RepeatApplicationService (approved applications only). */
@Component
@ConditionalOnProperty(name = "app.analytics.integration.member2", havingValue = "mock", matchIfMissing = true)
public class MockRepeatApplicationAdapter implements RepeatApplicationPort {

    private final MockDataset dataset;

    public MockRepeatApplicationAdapter(MockDataset dataset) {
        this.dataset = dataset;
    }

    @Override
    public List<RepeatApplicationInfo> findApprovedByStudentIds(Collection<Long> studentIds) {
        Set<Long> wanted = new HashSet<>(studentIds);
        return dataset.data().repeatApplications().stream().filter(r -> wanted.contains(r.studentId())).toList();
    }
}
