package com.workouthub.workout.api;

import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Everything the app needs to pre-fill an exercise the user adds to a new workout.
 *
 * <ul>
 *   <li>{@code historyMap}: the most recent reps/weight for every (position, set type)
 *       ever logged. Lookup key for "user adds set N of type T".</li>
 *   <li>{@code lastWorkoutLayout}: the exact sets from the last time this exercise was
 *       done. Used to pre-fill the whole exercise at once.</li>
 *   <li>{@code maxPosition}: the highest set position ever logged. Beyond it there is
 *       nothing to suggest.</li>
 * </ul>
 */
public record ExerciseHistory(
        @Schema(example = "1") int exerciseId,
        @Schema(example = "Bench Press (Barbell)") String exerciseName,
        OffsetDateTime lastPerformedAt,
        @Schema(example = "4") int maxPosition,
        List<SetSnapshot> historyMap,
        @Schema(description = "Null in upload responses: the uploading device already has it.")
        @Nullable List<SetSnapshot> lastWorkoutLayout
) {
}
