package com.workouthub.dev;

import com.workouthub.identity.AuthService;
import com.workouthub.identity.api.AuthResponse;
import com.workouthub.identity.api.LoginRequest;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lets Swagger UI's <em>Authorize</em> dialog log in with a username and password
 * (OAuth 2.0 "password" flow shape). It only wraps the normal login and exists only in the
 * {@code dev} profile; real clients use {@code POST /api/v1/auth/login}.
 */
@Hidden
@Profile("dev")
@RestController
@RequestMapping("/api/dev")
@RequiredArgsConstructor
class DevTokenController {

    private final AuthService authService;

    @PostMapping(path = "/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    AuthResponse token(@RequestParam String username, @RequestParam String password) {
        return authService.login(new LoginRequest(username, password));
    }
}
