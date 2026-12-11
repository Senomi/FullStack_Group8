package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.RegistrationPort;
import com.sis.analytics.integration.port.dto.RegisteredSubjectInfo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Stand-in for Member 02's RegistrationService (all mock registrations are CONFIRMED). */
@Component
@ConditionalOnProperty(name = "app.analytics.integration.member2", havingValue = "mock", matchIfMissing = true)
public class MockRegistrationAdapter implements RegistrationPort {

    private final MockDataset dataset;

    public MockRegistrationAdapter(MockDataset dataset) {
        this.dataset = dataset;
    }

    @Override
    public List<RegisteredSubjectInfo> findConfirmedRegistrations(Collection<Long> semesterIds) {
        Set<Long> wanted = new HashSet<>(semesterIds);
        return dataset.data().registrations().stream().filter(r -> wanted.contains(r.semesterId())).toList();
    }
}
