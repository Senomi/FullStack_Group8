package com.sis.analytics.integration.mock;

import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.security.CurrentUser;

/**
 * A stand-in user account. Send its username in the {@code X-Mock-User} header to act as it.
 *
 * @param note which test case a "golden" student covers, otherwise {@code null}
 */
public record MockUser(
        Long userId,
        String username,
        String displayName,
        AnalyticsRole role,
        Long studentId,
        Long lecturerId,
        String note) {

    public CurrentUser toCurrentUser() {
        return new CurrentUser(userId, username, displayName, role, studentId, lecturerId);
    }
}
