package com.workouthub.workout.domain;

import com.workouthub.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/** One performed set. Created only through {@link WorkoutExercise#addSet}. */
@Getter
@Entity
@Table(name = "workout_sets")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutSet extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_exercise_id", nullable = false)
    private WorkoutExercise workoutExercise;

    @Column(name = "position", nullable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(name = "set_type", nullable = false, length = 20)
    private SetType setType;

    @Column(name = "reps", nullable = false)
    private int reps;

    @Column(name = "weight_kg", nullable = false)
    private double weightKg;

    @Column(name = "performed_at", nullable = false)
    private OffsetDateTime performedAt;

    WorkoutSet(UUID id, WorkoutExercise workoutExercise, int position, SetType setType, int reps, double weightKg) {
        super(id);
        if (position < 1) throw new IllegalArgumentException("position must be >= 1");
        if (reps < 0) throw new IllegalArgumentException("reps must be >= 0");
        if (weightKg < 0) throw new IllegalArgumentException("weightKg must be >= 0");
        this.workoutExercise = workoutExercise;
        this.position = position;
        this.setType = setType;
        this.reps = reps;
        this.weightKg = weightKg;
        this.performedAt = workoutExercise.getPerformedAt();
    }

    /** Volume = weight x reps, the standard "tonnage" measure of training load. */
    public double volumeKg() {
        return weightKg * reps;
    }
}
