package com.workouthub.identity.domain;

import com.workouthub.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;
import java.util.UUID;

/**
 * An account: the credentials and identity of one person (athlete or, later, coach).
 * Profile data lives in {@link UserProfile} so authentication never has to load it.
 */
@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED) // for JPA only
public class User extends BaseEntity {

    @Column(name = "username", nullable = false, length = 30)
    private String username;

    @Column(name = "email", nullable = false, length = 320)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    private User(UUID id, String username, String email, String passwordHash) {
        super(id);
        this.username = normalizeUsername(username);
        this.email = normalizeEmail(email);
        this.passwordHash = passwordHash;
    }

    /** Creates a new account. The password must already be hashed. */
    public static User register(UUID id, String username, String email, String passwordHash) {
        return new User(id, username, email, passwordHash);
    }

    /** Usernames are case-insensitive: "Khamis" and "khamis" are the same account. */
    public static String normalizeUsername(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }

    /** Emails are compared case-insensitively too. */
    public static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
