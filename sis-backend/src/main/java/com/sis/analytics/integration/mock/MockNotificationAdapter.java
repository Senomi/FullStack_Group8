package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.NotificationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Collection;

/** Stand-in for Member 01's NotificationService: logs instead of storing notifications. */
@Component
@ConditionalOnProperty(name = "app.analytics.integration.member1", havingValue = "mock", matchIfMissing = true)
public class MockNotificationAdapter implements NotificationPort {

    private static final Logger log = LoggerFactory.getLogger(MockNotificationAdapter.class);

    @Override
    public void notifyStudents(Collection<Long> studentIds, String type, String title, String message, String link) {
        log.info("M4 mock notification [{}] to {} student(s): {} - {} ({})",
                type, studentIds.size(), title, message, link);
    }
}
