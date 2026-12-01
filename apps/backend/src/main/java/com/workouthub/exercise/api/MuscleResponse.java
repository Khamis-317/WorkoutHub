package com.workouthub.exercise.api;

import io.swagger.v3.oas.annotations.media.Schema;

public record MuscleResponse(
        @Schema(example = "7") Integer id,
        @Schema(example = "chest") String slug,
        @Schema(example = "Chest") String name
) {
}
