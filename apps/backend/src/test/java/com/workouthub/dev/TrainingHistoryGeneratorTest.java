package com.workouthub.dev;

import com.workouthub.dev.DemoAthlete.Level;
import com.workouthub.workout.domain.SetType;
import com.workouthub.workout.domain.Workout;
import com.workouthub.workout.domain.WorkoutSet;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TrainingHistoryGeneratorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);
    private static final DemoAthlete ATHLETE = new DemoAthlete("t", "T", "T", "Egypt", ZoneId.of("Africa/Cairo"), "",
            Level.INTERMEDIATE, TrainingPlans.PUSH_PULL_LEGS, 26, 0.85, 1.0, 18);

    @Test
    void sameSeedProducesTheSameHistory() {
        var first = generate(7);
        var second = generate(7);

        assertThat(first).hasSameSizeAs(second);
        assertThat(first.getFirst().getId()).isEqualTo(second.getFirst().getId());
        assertThat(first.getLast().getTotalVolumeKg()).isEqualTo(second.getLast().getTotalVolumeKg());
    }

    @Test
    void producesARealisticScheduleInThePast() {
        var workouts = generate(42);

        // 6 planned days a week for 26 weeks at ~85% attendance
        assertThat(workouts).hasSizeBetween(110, 150);
        assertThat(workouts).allSatisfy(w ->
                assertThat(w.getPerformedAt().toLocalDate()).isBefore(TODAY));
    }

    @Test
    void benchPressGetsStrongerOverTime() {
        var workouts = generate(42);
        var benchTopSets = workouts.stream()
                .flatMap(w -> w.getExercises().stream())
                .filter(e -> e.getExerciseId() == 1)
                .map(e -> e.getSets().stream().filter(s -> s.getSetType() == SetType.NORMAL)
                        .mapToDouble(WorkoutSet::getWeightKg).max().orElseThrow())
                .toList();

        double firstMonth = benchTopSets.subList(0, 4).stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        double lastMonth = benchTopSets.subList(benchTopSets.size() - 4, benchTopSets.size()).stream()
                .mapToDouble(Double::doubleValue).average().orElseThrow();
        assertThat(lastMonth).isGreaterThan(firstMonth * 1.05);
    }

    private static List<Workout> generate(long seed) {
        return new TrainingHistoryGenerator(new Random(seed), fakeCatalog()).generate(ATHLETE, UUID.randomUUID(), TODAY);
    }

    /** Every slug used by the plans, mapped to an id; bench press is 1 as in the real catalog. */
    private static Map<String, Integer> fakeCatalog() {
        var ids = new HashMap<String, Integer>();
        ids.put("bench-press-barbell", 1);
        TrainingPlans.ALL.stream()
                .flatMap(split -> split.days().stream())
                .flatMap(day -> day.slots().stream())
                .forEach(slot -> ids.putIfAbsent(slot.exerciseSlug(), ids.size() + 1));
        return ids;
    }
}
