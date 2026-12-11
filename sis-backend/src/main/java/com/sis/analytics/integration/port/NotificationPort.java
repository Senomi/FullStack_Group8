package com.sis.analytics.integration.port;

import java.util.Collection;

/**
 * Sends in-app notifications (Member 01: NotificationService.send).
 * Member 04 notifies students who are placed on a Dean's List (section 5.6).
 */
public interface NotificationPort {

    void notifyStudents(Collection<Long> studentIds, String type, String title, String message, String link);
}
