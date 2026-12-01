package com.workouthub.exercise.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/** One row of {@code exercise_muscles}: a muscle an exercise works, and how much. */
@Embeddable
public record MuscleTarget(
        @Column(name = "muscle_id", nullable = false) Integer muscleId,
        @Enumerated(EnumType.STRING) @Column(name = "role", nullable = false, length = 20) MuscleRole role
) {
}
