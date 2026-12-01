package com.workouthub.workout.api;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

public record ExerciseHistoryResponse(
        @Schema(description = "Send back as since next time")
        OffsetDateTime syncedAt,
        List<ExerciseHistory> exercises
) {
}
