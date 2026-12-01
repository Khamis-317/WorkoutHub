package com.workouthub.identity.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Typed configuration for access tokens, bound from {@code workouthub.security.jwt.*}.
 *
 * @param secret         Base64-encoded HMAC key, at least 256 bits (32 bytes) once decoded
 * @param issuer         value of the {@code iss} claim; tokens from another issuer are rejected
 * @param accessTokenTtl how long an access token stays valid, e.g. {@code 15m}
 */
@Validated
@ConfigurationProperties("workouthub.security.jwt")
public record JwtProperties(
        @NotBlank String secret,
        @NotBlank String issuer,
        @NotNull Duration accessTokenTtl
) {
}
