package com.workouthub.identity.security;

import java.util.List;
import java.util.UUID;

/**
 * The caller of the current request, rebuilt from the access token on every request.
 * Inject it into a controller method with {@code @AuthenticationPrincipal AuthenticatedUser user}.
 *
 * <p>It is built from the token alone: no database lookup per request. That is the main
 * benefit of a self-contained JWT, and the reason access tokens are short-lived.
 */
public record AuthenticatedUser(UUID id, String username, List<String> roles) {

    public AuthenticatedUser {
        roles = List.copyOf(roles);
    }
}
