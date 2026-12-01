package com.workouthub.exercise.api;

import com.workouthub.exercise.domain.Equipment;
import com.workouthub.exercise.domain.ExerciseType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record ExerciseResponse(
        @Schema(example = "1") Integer id,
        @Schema(example = "bench-press-barbell") String slug,
        @Schema(example = "Bench Press (Barbell)") String name,
        Equipment equipment,
        ExerciseType exerciseType,
        String instructions,
        @Schema(description = "Ids of the muscles this exercise mainly targets.") List<Integer> primaryMuscleIds,
        @Schema(description = "Ids of the muscles that assist.") List<Integer> secondaryMuscleIds
) {
}
