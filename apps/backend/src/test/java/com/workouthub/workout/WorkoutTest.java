package com.workouthub.workout;

import com.workouthub.workout.domain.SetType;
import com.workouthub.workout.domain.Visibility;
import com.workouthub.workout.domain.Workout;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorkoutTest {

    private final OffsetDateTime performedAt = OffsetDateTime.parse("2026-11-01T18:00:00Z");

    @Test
    void keepsTotalsInSyncAsSetsAreAdded() {
        var workout = Workout.log(UUID.randomUUID(), UUID.randomUUID(), performedAt, 60);
        var bench = workout.addExercise(UUID.randomUUID(), 1, 1);
        bench.addSet(UUID.randomUUID(), 1, SetType.WARMUP, 10, 40);
        bench.addSet(UUID.randomUUID(), 2, SetType.NORMAL, 5, 100);
        var pullUps = workout.addExercise(UUID.randomUUID(), 38, 2);
        pullUps.addSet(UUID.randomUUID(), 1, SetType.NORMAL, 8, 0);

        assertThat(workout.getSetCount()).isEqualTo(3);
        assertThat(workout.getTotalVolumeKg()).isEqualTo(900.0);
        assertThat(workout.exerciseIds()).containsExactly(1, 38);
    }

    @Test
    void childrenInheritTheWorkoutTimestamp() {
        var workout = Workout.log(UUID.randomUUID(), UUID.randomUUID(), performedAt, 60);
        var set = workout.addExercise(UUID.randomUUID(), 1, 1).addSet(UUID.randomUUID(), 1, SetType.NORMAL, 5, 100);

        assertThat(set.getPerformedAt()).isEqualTo(performedAt);
    }

    @Test
    void allowsExactlyOnePost() {
        var workout = Workout.log(UUID.randomUUID(), UUID.randomUUID(), performedAt, 60);
        workout.publish(UUID.randomUUID(), "Push", null, Visibility.PUBLIC);

        assertThatThrownBy(() -> workout.publish(UUID.randomUUID(), "Again", null, Visibility.PUBLIC))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsImpossibleValues() {
        assertThatThrownBy(() -> Workout.log(UUID.randomUUID(), UUID.randomUUID(), performedAt, 0))
                .isInstanceOf(IllegalArgumentException.class);

        var exercise = Workout.log(UUID.randomUUID(), UUID.randomUUID(), performedAt, 60).addExercise(UUID.randomUUID(), 1, 1);
        assertThatThrownBy(() -> exercise.addSet(UUID.randomUUID(), 1, SetType.NORMAL, -1, 100))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
