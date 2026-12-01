package com.workouthub.support;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Small helpers so tests read like API usage instead of MockMvc plumbing. */
public final class ApiClient {

    public static final String PASSWORD = "Sup3rSecret!";

    private final MockMvc mvc;

    public ApiClient(MockMvc mvc) {
        this.mvc = mvc;
    }

    /** Registers a brand-new user with a unique name and returns its credentials. */
    public RegisteredUser registerUser() throws Exception {
        var id = UUID.randomUUID();
        var username = "u" + id.toString().replace("-", "").substring(0, 12);
        var body = mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson(id, username, username + "@example.com")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return new RegisteredUser(id, username, JsonPath.read(body, "$.access_token"));
    }

    public ResultActions postJson(String path, String json, String token) throws Exception {
        return mvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    public ResultActions getJson(String path, String token) throws Exception {
        return mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    public static String registerJson(UUID id, String username, String email) {
        return """
                {"id": "%s", "username": "%s", "email": "%s", "password": "%s", "first_name": "Test"}
                """.formatted(id, username, email, PASSWORD);
    }

    public record RegisteredUser(UUID id, String username, String token) {
    }
}
