package com.workouthub.identity.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "dGVzdC1vbmx5LXNlY3JldC1rZXktZm9yLWludGVncmF0aW9uLXRlc3RzLTAwMDA=";
    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

    private final UUID userId = UUID.randomUUID();

    @Test
    void issuedTokenVerifiesBackToTheSameUser() {
        var service = service(SECRET, "workouthub", Clock.fixed(NOW, ZoneOffset.UTC));

        var token = service.issueAccessToken(userId, "demo", List.of("USER"));

        assertThat(token.expiresAt()).isEqualTo(NOW.plus(Duration.ofMinutes(15)));
        assertThat(service.verify(token.value()))
                .contains(new AuthenticatedUser(userId, "demo", List.of("USER")));
    }

    @Test
    void expiredTokenIsRejected() {
        var token = service(SECRET, "workouthub", Clock.fixed(NOW, ZoneOffset.UTC))
                .issueAccessToken(userId, "demo", List.of("USER"));
        var sixteenMinutesLater = service(SECRET, "workouthub", Clock.fixed(NOW.plusSeconds(16 * 60), ZoneOffset.UTC));

        assertThat(sixteenMinutesLater.verify(token.value())).isEmpty();
    }

    @Test
    void tokenSignedWithAnotherKeyOrIssuerIsRejected() {
        var clock = Clock.fixed(NOW, ZoneOffset.UTC);
        var token = service(SECRET, "workouthub", clock).issueAccessToken(userId, "demo", List.of("USER")).value();

        var otherKey = service("YW5vdGhlci1zZWNyZXQta2V5LXdpdGgtZW5vdWdoLWJ5dGVzLTEyMzQ1Njc4OTA=", "workouthub", clock);
        var otherIssuer = service(SECRET, "someone-else", clock);

        assertThat(otherKey.verify(token)).isEmpty();
        assertThat(otherIssuer.verify(token)).isEmpty();
        assertThat(otherKey.verify("garbage")).isEmpty();
    }

    @Test
    void refusesWeakKeys() {
        assertThatThrownBy(() -> service("c2hvcnQ=", "workouthub", Clock.systemUTC()))
                .isInstanceOf(IllegalStateException.class);
    }

    private static JwtService service(String secret, String issuer, Clock clock) {
        return new JwtService(new JwtProperties(secret, issuer, Duration.ofMinutes(15)), clock);
    }
}
