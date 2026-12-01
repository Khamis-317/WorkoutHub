package com.workouthub.identity;

import com.workouthub.common.error.ConflictException;
import com.workouthub.identity.api.AuthResponse;
import com.workouthub.identity.api.LoginRequest;
import com.workouthub.identity.api.RegisterRequest;
import com.workouthub.identity.domain.User;
import com.workouthub.identity.domain.UserProfile;
import com.workouthub.identity.domain.UserProfileRepository;
import com.workouthub.identity.domain.UserRepository;
import com.workouthub.identity.security.JwtService;
import com.workouthub.identity.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    /** Every account is a plain user until roles arrive in Phase 1. */
    private static final List<String> DEFAULT_ROLES = List.of("USER");

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Creates an account and its profile in one transaction, then logs the user in.
     *
     * @throws ConflictException if the id, username or email is already taken
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        var username = User.normalizeUsername(request.username());
        var email = User.normalizeEmail(request.email());

        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Username '%s' is already taken.".formatted(username));
        }
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists.");
        }
        if (userRepository.existsById(request.id())) {
            throw new ConflictException("Account id %s is already in use.".formatted(request.id()));
        }

        var user = userRepository.save(
                User.register(request.id(), username, email, passwordEncoder.encode(request.password())));
        profileRepository.save(UserProfile.builder()
                .user(user)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .country(request.country())
                .birthDate(request.birthDate())
                .bio(request.bio())
                .build());

        return issueToken(user.getId(), user.getUsername());
    }

    /**
     * Checks the password via Spring Security (which also defends against user-enumeration
     * timing attacks) and issues an access token.
     *
     * @throws BadCredentialsException if the identifier or password is wrong
     */
    public AuthResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.loginIdentifier(), request.password()));
        var principal = (LoginUser) authentication.getPrincipal();
        return issueToken(principal.id(), principal.username());
    }

    private AuthResponse issueToken(UUID userId, String username) {
        var token = jwtService.issueAccessToken(userId, username, DEFAULT_ROLES);
        return AuthResponse.bearer(token.value(), token.ttl().toSeconds(), userId, username);
    }
}
