package com.workouthub.workout.api;

import com.workouthub.workout.domain.SetType;
import com.workouthub.workout.domain.Visibility;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * A completed workout, exactly as the mobile app logged it offline. Every id is generated
 * on the device, which is what makes re-sending the same request safe (idempotent).
 */
public record WorkoutUploadRequest(
        @Schema(example = "8d3b6a52-6f0e-4b8e-9d0a-1c2b3d4e5f60") @NotNull UUID id,
        @Schema(example = "0c9f1e2d-3b4a-4c5d-8e7f-6a5b4c3d2e1f") @NotNull UUID postId,
        @Schema(example = "Push Day") @NotBlank @Size(max = 255) String title,
        @Schema(example = "New bench PR!") @Size(max = 2000) String caption,
        @Schema(example = "PUBLIC") @NotNull Visibility visibility,
        @Schema(description = "When the workout started, with the device's UTC offset.", example = "2026-11-30T18:30:00+02:00")
        @NotNull OffsetDateTime performedAt,
        @Schema(example = "65") @NotNull @Min(1) @Max(1440) Integer durationMinutes,
        @NotEmpty @Size(max = 50) List<@Valid @NotNull ExerciseEntry> exercises
) {

    public record ExerciseEntry(
            @Schema(example = "4a1b2c3d-5e6f-4a7b-8c9d-0e1f2a3b4c5d") @NotNull UUID id,
            @Schema(description = "Catalog exercise id (see GET /api/v1/exercises).", example = "1") @NotNull Integer exerciseId,
            @Schema(description = "1-based order in the workout.", example = "1") @NotNull @Min(1) Integer position,
            @NotEmpty @Size(max = 100) List<@Valid @NotNull SetEntry> sets
    ) {
    }

    public record SetEntry(
            @Schema(example = "9e8d7c6b-5a4f-4e3d-2c1b-0a9f8e7d6c5b") @NotNull UUID id,
            @Schema(description = "1-based order within the exercise.", example = "1") @NotNull @Min(1) Integer position,
            @Schema(example = "NORMAL") @NotNull SetType type,
            @Schema(example = "8") @NotNull @PositiveOrZero @Max(1000) Integer reps,
            @Schema(example = "80.0") @NotNull @PositiveOrZero @Max(2000) Double weightKg
    ) {
    }
}
