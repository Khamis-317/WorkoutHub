package com.workouthub.identity;

import com.workouthub.support.ApiClient;
import com.workouthub.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static com.workouthub.support.ApiClient.PASSWORD;
import static com.workouthub.support.ApiClient.registerJson;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class AuthApiTest {

    @Autowired
    MockMvc mvc;

    ApiClient api;

    @BeforeEach
    void setUp() {
        api = new ApiClient(mvc);
    }

    @Test
    void registerReturnsTokenAndNormalisesUsername() throws Exception {
        var id = UUID.randomUUID();
        var username = "Mixed_" + id.toString().substring(0, 8);

        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(id, username, username.toUpperCase() + "@Example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.access_token", notNullValue()))
                .andExpect(jsonPath("$.token_type", is("Bearer")))
                .andExpect(jsonPath("$.user_id", is(id.toString())))
                .andExpect(jsonPath("$.username", is(username.toLowerCase())));
    }

    @Test
    void loginWorksWithUsernameOrEmailInAnyCase() throws Exception {
        var user = api.registerUser();

        for (var identifier : new String[]{user.username().toUpperCase(), user.username() + "@EXAMPLE.com"}) {
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"login_identifier": "%s", "password": "%s"}""".formatted(identifier, PASSWORD)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.user_id", is(user.id().toString())));
        }
    }

    @Test
    void wrongPasswordIsRejectedWithProblemDetails() throws Exception {
        var user = api.registerUser();

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"login_identifier": "%s", "password": "wrong-password"}""".formatted(user.username())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is("invalid_credentials")));
    }

    @Test
    void duplicateUsernameIsAConflict() throws Exception {
        var user = api.registerUser();

        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(UUID.randomUUID(), user.username().toUpperCase(), "other-" + user.username() + "@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is("conflict")));
    }

    @Test
    void invalidFieldsAreReportedWithJsonNames() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id": "%s", "username": "x", "email": "not-an-email", "password": "short"}
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("validation_failed")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("first_name")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("email")));
    }

    @Test
    void protectedEndpointsNeedAValidToken() throws Exception {
        mvc.perform(get("/api/v1/exercises"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is("unauthenticated")));

        mvc.perform(get("/api/v1/exercises").header("Authorization", "Bearer not.a.jwt"))
                .andExpect(status().isUnauthorized());
    }
}
