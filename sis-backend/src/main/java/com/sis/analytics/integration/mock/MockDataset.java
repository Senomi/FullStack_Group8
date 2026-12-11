package com.sis.analytics.integration.mock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Holds the demo data set while at least one teammate is still mocked.
 * <p>
 * Switches (all default to {@code mock}; set to {@code real} once that teammate's module
 * and Member 04's real adapter exist):
 * <pre>
 * app.analytics.integration.member1 = mock | real   (users, students, disciplinary, notifications)
 * app.analytics.integration.member2 = mock | real   (calendar, subjects, registrations, repeats)
 * app.analytics.integration.member3 = mock | real   (published results)
 * </pre>
 */
@Component
@ConditionalOnExpression("'${app.analytics.integration.member1:mock}' == 'mock'"
        + " or '${app.analytics.integration.member2:mock}' == 'mock'"
        + " or '${app.analytics.integration.member3:mock}' == 'mock'")
public class MockDataset {

    private static final Logger log = LoggerFactory.getLogger(MockDataset.class);

    private final MockData data;

    public MockDataset(Environment environment) {
        this.data = MockDataFactory.build();
        List<String> mocked = new ArrayList<>();
        for (int member = 1; member <= 3; member++) {
            String value = environment.getProperty("app.analytics.integration.member" + member, "mock");
            if ("mock".equals(value.toLowerCase(Locale.ROOT))) {
                mocked.add(String.valueOf(member));
            }
        }
        log.warn("M4 analytics: using MOCK data for Member(s) {} ({} students, {} results). "
                        + "Set app.analytics.integration.memberN=real after integration.",
                String.join(", ", mocked), data.students().size(), data.results().size());
    }

    public MockData data() {
        return data;
    }
}
