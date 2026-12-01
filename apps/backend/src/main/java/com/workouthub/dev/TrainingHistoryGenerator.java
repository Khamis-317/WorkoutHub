package com.workouthub.dev;

import com.workouthub.dev.TrainingPlans.Day;
import com.workouthub.dev.TrainingPlans.Slot;
import com.workouthub.workout.domain.SetType;
import com.workouthub.workout.domain.Visibility;
import com.workouthub.workout.domain.Workout;
import com.workouthub.workout.domain.WorkoutExercise;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Turns a {@link DemoAthlete} into months of believable workouts: a fixed weekly schedule
 * with skipped sessions, progressive overload with diminishing returns, a deload every
 * seventh week, warm-up sets before heavy barbell work, fatigue on the last sets and the
 * occasional drop set. Pure logic, no database: given the same {@link Random} it always
 * produces the same history.
 */
final class TrainingHistoryGenerator {

    private static final double DELOAD_FACTOR = 0.85;
    private static final int DELOAD_EVERY_WEEKS = 7;
    private static final List<String> CAPTIONS = List.of(
            "Felt strong today.", "New PR!", "Tough one, but done.", "Short on time, kept it tight.",
            "Back after a few days off.", "Great pump.", "Form focus today.", "Legs are cooked.");

    private final Random random;
    private final Map<String, Integer> exerciseIdBySlug;

    TrainingHistoryGenerator(Random random, Map<String, Integer> exerciseIdBySlug) {
        this.random = random;
        this.exerciseIdBySlug = exerciseIdBySlug;
    }

    List<Workout> generate(DemoAthlete athlete, UUID userId, LocalDate today) {
        var trainingDays = weekdaysFor(athlete.split().daysPerWeek());
        var firstMonday = today.minusWeeks(athlete.weeksOfHistory()).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var exposures = new HashMap<String, Integer>(); // how often each exercise has been trained so far
        var workouts = new ArrayList<Workout>();
        int nextDay = 0;

        for (int week = 0; week < athlete.weeksOfHistory(); week++) {
            boolean deload = week % DELOAD_EVERY_WEEKS == DELOAD_EVERY_WEEKS - 1;
            for (var dayOfWeek : trainingDays) {
                var date = firstMonday.plusWeeks(week).with(TemporalAdjusters.nextOrSame(dayOfWeek));
                if (!date.isBefore(today)) {
                    return workouts;
                }
                if (random.nextDouble() > athlete.attendance()) {
                    continue; // skipped; the next session picks up where the plan left off
                }
                var day = athlete.split().days().get(nextDay++ % athlete.split().days().size());
                workouts.add(buildWorkout(athlete, userId, date, day, deload, exposures));
            }
        }
        return workouts;
    }

    private Workout buildWorkout(DemoAthlete athlete, UUID userId, LocalDate date, Day day, boolean deload,
                                 Map<String, Integer> exposures) {
        var startTime = LocalTime.of(clamp(athlete.preferredHour() + random.nextInt(3) - 1, 6, 22), random.nextInt(60));
        var performedAt = date.atTime(startTime).atZone(athlete.zone()).toOffsetDateTime();

        int totalSets = day.slots().stream().mapToInt(Slot::sets).sum() + 2;
        int duration = (int) Math.round(8 + totalSets * 2.6 + random.nextGaussian() * 6);
        var workout = Workout.log(DemoIds.uuid(random), userId, performedAt, Math.max(20, duration));

        for (int i = 0; i < day.slots().size(); i++) {
            var slot = day.slots().get(i);
            var exerciseId = exerciseIdBySlug.get(slot.exerciseSlug());
            if (exerciseId == null) {
                throw new IllegalStateException("Exercise '%s' is not in the catalog".formatted(slot.exerciseSlug()));
            }
            int exposure = exposures.merge(slot.exerciseSlug(), 1, Integer::sum) - 1;
            var exercise = workout.addExercise(DemoIds.uuid(random), exerciseId, i + 1);
            boolean isLastSlot = i == day.slots().size() - 1;
            addSets(exercise, slot, athlete, exposure, deload, i == 0, isLastSlot);
        }

        workout.publish(DemoIds.uuid(random), day.title(), randomCaption(), randomVisibility());
        return workout;
    }

    private void addSets(WorkoutExercise exercise, Slot slot, DemoAthlete athlete, int exposure,
                         boolean deload, boolean isFirstSlot, boolean isLastSlot) {
        int position = 1;
        if (slot.isBodyweight()) {
            int reps = (int) Math.round(slot.reps() * athlete.level().repFactor) + Math.min(8, exposure / 8);
            for (int s = 0; s < slot.sets(); s++) {
                exercise.addSet(DemoIds.uuid(random), position++, SetType.NORMAL, fatigued(reps, s, slot.sets()), 0);
            }
            return;
        }

        double workingKg = workingWeight(slot, athlete, exposure, deload);
        if (isFirstSlot && slot.incrementKg() == 2.5 && workingKg >= 50) {
            exercise.addSet(DemoIds.uuid(random), position++, SetType.WARMUP, 8, round(workingKg * 0.5, slot));
            exercise.addSet(DemoIds.uuid(random), position++, SetType.WARMUP, 4, round(workingKg * 0.75, slot));
        }
        for (int s = 0; s < slot.sets(); s++) {
            exercise.addSet(DemoIds.uuid(random), position++, SetType.NORMAL, fatigued(slot.reps(), s, slot.sets()), workingKg);
        }
        if (isLastSlot && random.nextDouble() < 0.3) {
            exercise.addSet(DemoIds.uuid(random), position, SetType.DROP, slot.reps() + 3, round(workingKg * 0.7, slot));
        }
    }

    /** Progressive overload: strength grows with each exposure, but more slowly over time. */
    private double workingWeight(Slot slot, DemoAthlete athlete, int exposure, boolean deload) {
        var level = athlete.level();
        double progress = 1 + level.gainPerSession * exposure / (1 + exposure / 60.0);
        double noise = 1 + random.nextGaussian() * 0.015;
        double kg = slot.baseKg() * level.weightFactor * athlete.strengthFactor() * progress * noise;
        return round(deload ? kg * DELOAD_FACTOR : kg, slot);
    }

    /** Target reps, +/-1, with the last set sometimes falling short. */
    private int fatigued(int targetReps, int setIndex, int totalSets) {
        int reps = targetReps + random.nextInt(3) - 1;
        if (setIndex == totalSets - 1 && random.nextDouble() < 0.4) {
            reps--;
        }
        return Math.max(1, reps);
    }

    private static double round(double kg, Slot slot) {
        double step = slot.incrementKg();
        return Math.max(step, Math.round(kg / step) * step);
    }

    private String randomCaption() {
        return random.nextDouble() < 0.25 ? CAPTIONS.get(random.nextInt(CAPTIONS.size())) : null;
    }

    private Visibility randomVisibility() {
        double roll = random.nextDouble();
        return roll < 0.75 ? Visibility.PUBLIC : roll < 0.95 ? Visibility.FOLLOWERS : Visibility.PRIVATE;
    }

    private static List<DayOfWeek> weekdaysFor(int daysPerWeek) {
        return switch (daysPerWeek) {
            case 3 -> List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);
            case 4 -> List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
            case 5 -> List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
            case 6 -> List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
            default -> throw new IllegalArgumentException("Unsupported days per week: " + daysPerWeek);
        };
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
