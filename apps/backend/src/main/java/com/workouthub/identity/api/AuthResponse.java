package com.workouthub.identity.api;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Field names follow the OAuth 2.0 token response ({@code access_token}, {@code token_type},
 * {@code expires_in}) so generic HTTP tools, including Swagger UI, understand it.
 */
public record AuthResponse(
        @Schema(description = "Send as 'Authorization: Bearer <access_token>'.")
        String accessToken,
        @Schema(example = "Bearer")
        String tokenType,
        @Schema(description = "Seconds until the access token expires.", example = "900")
        long expiresIn,
        UUID userId,
        String username
) {

    public static AuthResponse bearer(String accessToken, long expiresInSeconds, UUID userId, String username) {
        return new AuthResponse(accessToken, "Bearer", expiresInSeconds, userId, username);
    }
}
