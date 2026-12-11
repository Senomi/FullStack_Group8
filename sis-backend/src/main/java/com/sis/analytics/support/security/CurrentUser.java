package com.sis.analytics.support.security;

import java.util.Arrays;

/**
 * The logged-in user as Member 04 needs it.
 *
 * @param studentId set only for STUDENT users (their student profile id)
 * @param lecturerId set only for LECTURER users
 */
public record CurrentUser(
        Long userId,
        String username,
        String displayName,
        AnalyticsRole role,
        Long studentId,
        Long lecturerId) {

    public boolean hasAnyRole(AnalyticsRole... roles) {
        return Arrays.asList(roles).contains(role);
    }

    public boolean isStudent() {
        return role == AnalyticsRole.STUDENT;
    }
}
