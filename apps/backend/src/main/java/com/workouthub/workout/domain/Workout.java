package com.workouthub.workout.domain;

import com.workouthub.common.persistence.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A logged training session: the <b>aggregate root</b> of the tracking model.
 *
 * <p>Exercises, sets and the post are only ever created through this class, and are saved
 * and deleted with it (cascade). That gives us one consistency boundary: totals such as
 * {@code totalVolumeKg} are kept correct by the aggregate itself, never by callers.
 */
@Getter
@Entity
@Table(name = "workouts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Workout extends BaseEntity {

    /** Owner. Referenced by id: the identity module owns users. */
    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    /** When the session happened, according to the device that logged it. */
    @Column(name = "performed_at", nullable = false)
    private OffsetDateTime performedAt;

    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    @Column(name = "total_volume_kg", nullable = false)
    private double totalVolumeKg;

    @Column(name = "set_count", nullable = false)
    private int setCount;

    @OrderBy("position")
    @OneToMany(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkoutExercise> exercises = new ArrayList<>();

    @OneToOne(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
    private WorkoutPost post;

    private Workout(UUID id, UUID userId, OffsetDateTime performedAt, int durationMinutes) {
        super(id);
        if (durationMinutes < 1) throw new IllegalArgumentException("durationMinutes must be >= 1");
        this.userId = Objects.requireNonNull(userId);
        this.performedAt = Objects.requireNonNull(performedAt);
        this.durationMinutes = durationMinutes;
    }

    /** Starts a new workout record. Add exercises and sets, then {@link #publish} it. */
    public static Workout log(UUID id, UUID userId, OffsetDateTime performedAt, int durationMinutes) {
        return new Workout(id, userId, performedAt, durationMinutes);
    }

    public WorkoutExercise addExercise(UUID id, int exerciseId, int position) {
        var exercise = new WorkoutExercise(id, this, exerciseId, position);
        exercises.add(exercise);
        return exercise;
    }

    /** Creates the workout's (single) social post. */
    public WorkoutPost publish(UUID postId, String title, String caption, Visibility visibility) {
        if (post != null) throw new IllegalStateException("Workout " + getId() + " already has a post");
        this.post = new WorkoutPost(postId, this, title, caption, visibility);
        return post;
    }

    public boolean isOwnedBy(UUID candidateUserId) {
        return userId.equals(candidateUserId);
    }

    public List<WorkoutExercise> getExercises() {
        return Collections.unmodifiableList(exercises);
    }

    /** Ids of the catalog exercises performed in this workout, without duplicates. */
    public List<Integer> exerciseIds() {
        return exercises.stream().map(WorkoutExercise::getExerciseId).distinct().toList();
    }

    void onSetAdded(WorkoutSet set) {
        totalVolumeKg += set.volumeKg();
        setCount++;
    }
}
