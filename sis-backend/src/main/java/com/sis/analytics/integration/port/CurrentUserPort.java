package com.sis.analytics.integration.port;

import com.sis.analytics.support.security.CurrentUser;

import java.util.Optional;

/**
 * Who is calling (Member 01: JWT authentication).
 * <p>
 * Real adapter at integration: read the authenticated principal from Spring Security's
 * {@code SecurityContextHolder} (the JWT carries userId and role) and look up the linked
 * student or lecturer id through Member 01's StudentService / LecturerService.
 */
public interface CurrentUserPort {

    /** The logged-in user, or empty when the request is anonymous. */
    Optional<CurrentUser> currentUser();
}
