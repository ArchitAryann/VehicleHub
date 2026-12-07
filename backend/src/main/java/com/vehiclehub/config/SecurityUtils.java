package com.vehiclehub.config;

import com.vehiclehub.exception.UnauthorizedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static CustomUserDetails getCurrentUserDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new UnauthorizedException("You must be logged in to perform this action.");
        }
        if (auth.getPrincipal() instanceof CustomUserDetails details) {
            return details;
        }
        throw new UnauthorizedException("Invalid authentication principal.");
    }

    public static Long getCurrentUserId() {
        return getCurrentUserDetails().getId();
    }
}
