package com.workouthub.identity.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    /** Arguments must already be normalised (see {@link User#normalizeUsername}). */
    boolean existsByUsername(String username);

    /** Arguments must already be normalised (see {@link User#normalizeEmail}). */
    boolean existsByEmail(String email);

    /** Looks a user up by a login identifier that may be either a username or an email. */
    default Optional<User> findByLoginIdentifier(String identifier) {
        var normalized = User.normalizeEmail(identifier); // same rule for both fields
        return findByUsernameOrEmail(normalized, normalized);
    }

    Optional<User> findByUsernameOrEmail(String username, String email);
}
