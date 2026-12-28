package com.university.sfis.security;

import com.university.sfis.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Convenience accessor for the authenticated principal.
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static CustomUserDetails get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !(authentication.getPrincipal() instanceof CustomUserDetails details)) {
            throw new UnauthorizedException("No authenticated user");
        }
        return details;
    }

    public static Long id() {
        return get().getId();
    }

    public static String email() {
        return get().getUsername();
    }
}
