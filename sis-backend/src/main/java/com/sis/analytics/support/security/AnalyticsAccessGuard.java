package com.sis.analytics.support.security;

import com.sis.analytics.integration.port.CurrentUserPort;
import com.sis.analytics.support.exception.AnalyticsBadRequestException;
import com.sis.analytics.support.exception.AnalyticsForbiddenException;
import com.sis.analytics.support.exception.AnalyticsUnauthorizedException;
import org.springframework.stereotype.Component;

/**
 * Role and ownership checks for the analytics endpoints.
 * <p>
 * Every endpoint also carries {@code @PreAuthorize}, which starts working once Member 01's
 * SecurityConfig enables method security. This guard enforces the same roles today, and it
 * always enforces the golden rule: a student may only read their own data (section 3).
 */
@Component
public class AnalyticsAccessGuard {

    /** Path value accepted in place of a student id by a logged-in student. */
    public static final String ME = "me";

    private final CurrentUserPort currentUserPort;

    public AnalyticsAccessGuard(CurrentUserPort currentUserPort) {
        this.currentUserPort = currentUserPort;
    }

    /** The logged-in user, or 401. */
    public CurrentUser requireUser() {
        return currentUserPort.currentUser()
                .orElseThrow(() -> new AnalyticsUnauthorizedException("Authentication is required"));
    }

    /** The logged-in user if their role is allowed, otherwise 403. */
    public CurrentUser requireAnyRole(AnalyticsRole... allowed) {
        CurrentUser user = requireUser();
        if (!user.hasAnyRole(allowed)) {
            throw new AnalyticsForbiddenException("Role " + user.role() + " is not allowed to use this endpoint");
        }
        return user;
    }

    /**
     * Resolves a {studentId} path value. {@code me} becomes the logged-in student's id.
     * A student asking for any other student's id gets 403.
     */
    public Long resolveStudentId(String pathValue, AnalyticsRole... allowed) {
        CurrentUser user = requireAnyRole(allowed);
        if (pathValue == null || pathValue.isBlank()) {
            throw new AnalyticsBadRequestException("Student id is required");
        }
        if (ME.equalsIgnoreCase(pathValue.trim())) {
            if (!user.isStudent() || user.studentId() == null) {
                throw new AnalyticsBadRequestException("'me' can only be used by a logged-in student");
            }
            return user.studentId();
        }
        long studentId;
        try {
            studentId = Long.parseLong(pathValue.trim());
        } catch (NumberFormatException ex) {
            throw new AnalyticsBadRequestException("Student id must be a number or 'me'");
        }
        if (user.isStudent() && (user.studentId() == null || user.studentId() != studentId)) {
            throw new AnalyticsForbiddenException("Students can only access their own data");
        }
        return studentId;
    }

    /** The logged-in student's own id (for the /my endpoints), otherwise 403. */
    public Long requireOwnStudentId() {
        CurrentUser user = requireAnyRole(AnalyticsRole.STUDENT);
        if (user.studentId() == null) {
            throw new AnalyticsForbiddenException("This account is not linked to a student profile");
        }
        return user.studentId();
    }
}
