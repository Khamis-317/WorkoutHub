package com.workouthub.workout.api;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

public record ExerciseHistoryResponse(
        @Schema(description = "Server time of this sync. Send it back as 'since' next time to get only what changed.")
        OffsetDateTime syncedAt,
        @Schema(description = "Most recently performed first.")
        List<ExerciseHistory> exercises
) {
}
