package com.workouthub.identity.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Issues and verifies HS256-signed access tokens.
 *
 * <p>Token layout: {@code sub} = user id (immutable, unlike the username),
 * {@code username}, {@code roles}, plus the standard {@code iss}/{@code iat}/{@code exp}.
 */
@Service
public class JwtService {

    private static final String USERNAME_CLAIM = "username";
    private static final String ROLES_CLAIM = "roles";
    private static final int MIN_KEY_BYTES = 32; // HS256 needs a 256-bit key

    private final SecretKey signingKey;
    private final JwtParser parser;
    private final String issuer;
    private final Duration accessTokenTtl;
    private final Clock clock;

    public JwtService(JwtProperties properties, Clock clock) {
        byte[] keyBytes = Decoders.BASE64.decode(properties.secret());
        if (keyBytes.length < MIN_KEY_BYTES) {
            throw new IllegalStateException(
                    "workouthub.security.jwt.secret must decode to at least " + MIN_KEY_BYTES + " bytes");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.issuer = properties.issuer();
        this.accessTokenTtl = properties.accessTokenTtl();
        this.clock = clock;
        this.parser = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .clock(() -> Date.from(clock.instant()))
                .build();
    }

    public IssuedToken issueAccessToken(UUID userId, String username, Collection<String> roles) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(accessTokenTtl);
        String token = Jwts.builder()
                .subject(userId.toString())
                .issuer(issuer)
                .claim(USERNAME_CLAIM, username)
                .claim(ROLES_CLAIM, List.copyOf(roles))
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        return new IssuedToken(token, expiresAt, accessTokenTtl);
    }

    /**
     * Verifies signature, issuer and expiry, then rebuilds the caller.
     *
     * @return the caller, or empty if the token is invalid for any reason
     */
    public Optional<AuthenticatedUser> verify(String token) {
        try {
            Claims claims = parser.parseSignedClaims(token).getPayload();
            var userId = UUID.fromString(claims.getSubject());
            var username = claims.get(USERNAME_CLAIM, String.class);
            List<?> rawRoles = claims.get(ROLES_CLAIM, List.class);
            var roles = rawRoles == null ? List.<String>of() : rawRoles.stream().map(String::valueOf).toList();
            return Optional.of(new AuthenticatedUser(userId, username, roles));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** A freshly signed token and when it stops being valid. */
    public record IssuedToken(String value, Instant expiresAt, Duration ttl) {
    }
}
