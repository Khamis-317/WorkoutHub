package com.workouthub.identity.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record RegisterRequest(
        @Schema(description = "Client-generated id for the new account (offline-first: the app knows its user id before syncing).",
                example = "5f0c4b9e-2d1a-4c55-9a6e-3a1f2b7c8d90")
        @NotNull
        UUID id,

        @Schema(description = "3-30 characters: letters, digits, '_' and '.'. Case-insensitive.", example = "iron_khamis")
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9_.]{3,30}$",
                message = "must be 3-30 characters of letters, digits, '_' or '.'")
        String username,

        @Schema(example = "khamis@example.com")
        @NotBlank
        @Email
        @Size(max = 320)
        String email,

        @Schema(example = "Str0ngPassw0rd!")
        @NotBlank
        @Size(min = 8, max = 128)
        String password,

        @Schema(example = "Mohamed")
        @NotBlank
        @Size(max = 100)
        String firstName,

        @Schema(example = "Khamis")
        @Size(max = 100)
        String lastName,

        @Schema(example = "Egypt")
        @Size(max = 100)
        String country,

        @Schema(example = "2000-01-15")
        @Past
        LocalDate birthDate,

        @Schema(example = "Powerlifting and pull-ups.")
        @Size(max = 500)
        String bio
) {
}
