package com.sis.analytics.integration.mock;

import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.web.AnalyticsResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Developer helpers that exist only while Member 01 is mocked
 * ({@code app.analytics.integration.member1=mock}, the default). Not part of the agreed API.
 */
@RestController
@RequestMapping("/api/v1/analytics/dev")
@ConditionalOnProperty(name = "app.analytics.integration.member1", havingValue = "mock", matchIfMissing = true)
public class MockDevController {

    /** A user you can act as: send {@code X-Mock-User: <username>}. */
    public record MockUserView(String username, String displayName, AnalyticsRole role, Long studentId, String note) {
    }

    /** Counts that show the mock data and the "published only" rule at a glance. */
    public record MockSummary(Map<Integer, Long> studentsPerBatch, long visibleResults, long hiddenResults,
                              long registrations, long disciplinaryRecords, long approvedRepeatApplications) {
    }

    private final MockDataset dataset;

    public MockDevController(MockDataset dataset) {
        this.dataset = dataset;
    }

    /** Staff accounts and the golden students first, then everyone else. */
    @GetMapping("/mock-users")
    public AnalyticsResponse<List<MockUserView>> users() {
        List<MockUserView> users = dataset.data().users().stream()
                .sorted((a, b) -> {
                    int rank = Integer.compare(order(a), order(b));
                    return rank != 0 ? rank : a.username().compareTo(b.username());
                })
                .map(user -> new MockUserView(user.username(), user.displayName(), user.role(), user.studentId(),
                        user.note()))
                .toList();
        return AnalyticsResponse.ok("Send the header " + MockCurrentUserAdapter.HEADER + ": <username>", users);
    }

    @GetMapping("/mock-summary")
    public AnalyticsResponse<MockSummary> summary() {
        MockData data = dataset.data();
        Map<Integer, Long> perBatch = new TreeMap<>();
        data.students().forEach(s -> perBatch.merge(s.intakeYear(), 1L, Long::sum));
        LocalDateTime now = LocalDateTime.now();
        long visible = data.results().stream().filter(r -> r.visibleAt(now)).count();
        return AnalyticsResponse.ok("Mock data summary", new MockSummary(perBatch, visible,
                data.results().size() - visible, data.registrations().size(), data.disciplinaryRecords().size(),
                data.repeatApplications().size()));
    }

    private static int order(MockUser user) {
        if (user.role() != AnalyticsRole.STUDENT) {
            return 0;
        }
        return user.note() != null ? 1 : 2;
    }
}
