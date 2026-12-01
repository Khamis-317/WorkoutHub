package com.workouthub.workout.api;

import com.workouthub.workout.domain.SetType;
import io.swagger.v3.oas.annotations.media.Schema;

/** A remembered set: what the user did at this position with this set type. */
public record SetSnapshot(
        @Schema(example = "1") int position,
        @Schema(example = "NORMAL") SetType setType,
        @Schema(example = "8") int reps,
        @Schema(example = "80.0") double weightKg
) {
}
