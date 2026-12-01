package com.workouthub.identity.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @Schema(description = "Username or email, case-insensitive.", example = "demo")
        @NotBlank
        @Size(max = 320)
        String loginIdentifier,

        @Schema(example = "Password123!")
        @NotBlank
        @Size(max = 128)
        String password
) {
}
