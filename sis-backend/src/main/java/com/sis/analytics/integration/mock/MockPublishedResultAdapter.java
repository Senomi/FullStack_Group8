package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.PublishedResultPort;
import com.sis.analytics.integration.port.dto.PublishedResultInfo;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Stand-in for Member 03's StudentResultService. Applies the same rule the real source must:
 * only PUBLISHED results are returned (APPROVED and not-yet-due SCHEDULED rows stay hidden).
 */
@Component
@ConditionalOnProperty(name = "app.analytics.integration.member3", havingValue = "mock", matchIfMissing = true)
public class MockPublishedResultAdapter implements PublishedResultPort {

    private final MockDataset dataset;

    public MockPublishedResultAdapter(MockDataset dataset) {
        this.dataset = dataset;
    }

    @Override
    public List<PublishedResultInfo> findByStudentId(Long studentId) {
        return published(result -> result.studentId().equals(studentId));
    }

    @Override
    public List<PublishedResultInfo> findByStudentIds(Collection<Long> studentIds) {
        Set<Long> wanted = new HashSet<>(studentIds);
        return published(result -> wanted.contains(result.studentId()));
    }

    @Override
    public List<PublishedResultInfo> findBySubjectId(Long subjectId) {
        return published(result -> result.subjectId().equals(subjectId));
    }

    @Override
    public List<PublishedResultInfo> findAll() {
        return published(result -> true);
    }

    private List<PublishedResultInfo> published(Predicate<MockResult> filter) {
        LocalDateTime now = LocalDateTime.now();
        return dataset.data().results().stream()
                .filter(result -> result.visibleAt(now))
                .filter(filter)
                .map(MockResult::toPublished)
                .toList();
    }
}
