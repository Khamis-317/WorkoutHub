package com.workouthub.exercise.api;

import java.util.List;

/** The full catalog. The mobile app downloads it once and caches it locally. */
public record ExerciseCatalogResponse(List<MuscleResponse> muscles, List<ExerciseResponse> exercises) {
}
