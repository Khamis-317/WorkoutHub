package com.workouthub.exercise.domain;

/**
 * What a set of this exercise records. It decides which fields the app shows when logging:
 * e.g. WEIGHT_REPS shows kg + reps, DURATION shows a timer, ASSISTED_BODYWEIGHT shows
 * the assistance weight (lower is harder).
 */
public enum ExerciseType {
    WEIGHT_REPS,
    BODYWEIGHT_REPS,
    WEIGHTED_BODYWEIGHT,
    ASSISTED_BODYWEIGHT,
    DURATION,
    DISTANCE_DURATION,
    WEIGHT_DISTANCE
}
