package com.workouthub.workout.api;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Returned for both a fresh upload (201) and a repeated one (200). Includes refreshed history
 * for the exercises in this workout, so the device can update its cache without another call.
 */
public record WorkoutUploadResponse(
        UUID workoutId,
        OffsetDateTime syncedAt,
        @Schema(example = "12450.0") double totalVolumeKg,
        @Schema(example = "18") int setCount,
        List<ExerciseHistory> exerciseHistory
) {
}
