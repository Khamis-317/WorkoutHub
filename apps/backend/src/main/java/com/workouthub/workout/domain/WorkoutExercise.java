package com.workouthub.workout.domain;

import com.workouthub.common.persistence.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * One exercise as performed inside a {@link Workout}. Created only through
 * {@link Workout#addExercise}.
 *
 * <p>The catalog exercise is referenced by id ({@code exerciseId}) rather than by a JPA
 * association: aggregates point at other aggregates by identity, which keeps modules
 * decoupled and avoids loading the catalog when we load a workout.
 */
@Getter
@Entity
@Table(name = "workout_exercises")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutExercise extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_id", nullable = false)
    private Workout workout;

    @Column(name = "exercise_id", nullable = false)
    private int exerciseId;

    @Column(name = "position", nullable = false)
    private int position;

    @Column(name = "performed_at", nullable = false)
    private OffsetDateTime performedAt;

    @OrderBy("position")
    @OneToMany(mappedBy = "workoutExercise", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkoutSet> sets = new ArrayList<>();

    WorkoutExercise(UUID id, Workout workout, int exerciseId, int position) {
        super(id);
        if (position < 1) throw new IllegalArgumentException("position must be >= 1");
        this.workout = workout;
        this.exerciseId = exerciseId;
        this.position = position;
        this.performedAt = workout.getPerformedAt();
    }

    public WorkoutSet addSet(UUID id, int position, SetType setType, int reps, double weightKg) {
        var set = new WorkoutSet(id, this, position, setType, reps, weightKg);
        sets.add(set);
        workout.onSetAdded(set);
        return set;
    }

    public List<WorkoutSet> getSets() {
        return Collections.unmodifiableList(sets);
    }
}
