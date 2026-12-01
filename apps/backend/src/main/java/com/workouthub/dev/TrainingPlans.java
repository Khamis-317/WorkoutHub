package com.workouthub.dev;

import java.util.List;

/**
 * Realistic training splits used to generate demo history. Weights are typical working
 * weights (kg) for an intermediate lifter; the seeder scales them per athlete.
 */
final class TrainingPlans {

    /** One exercise in a training day: sets x target reps at a base weight (0 = bodyweight). */
    record Slot(String exerciseSlug, int sets, int reps, double baseKg, double incrementKg) {

        boolean isBodyweight() {
            return baseKg == 0;
        }
    }

    record Day(String title, List<Slot> slots) {
    }

    record Split(String name, int daysPerWeek, List<Day> days) {
    }

    private static Slot barbell(String slug, int sets, int reps, double kg) {
        return new Slot(slug, sets, reps, kg, 2.5);
    }

    private static Slot dumbbell(String slug, int sets, int reps, double kg) {
        return new Slot(slug, sets, reps, kg, 2);
    }

    private static Slot stack(String slug, int sets, int reps, double kg) {
        return new Slot(slug, sets, reps, kg, 5);
    }

    private static Slot bodyweight(String slug, int sets, int reps) {
        return new Slot(slug, sets, reps, 0, 0);
    }

    static final Split PUSH_PULL_LEGS = new Split("Push / Pull / Legs", 6, List.of(
            new Day("Push", List.of(
                    barbell("bench-press-barbell", 4, 6, 80),
                    dumbbell("incline-bench-press-dumbbell", 3, 10, 28),
                    dumbbell("shoulder-press-dumbbell", 3, 10, 24),
                    dumbbell("lateral-raise-dumbbell", 3, 15, 10),
                    stack("triceps-rope-pushdown-cable", 3, 12, 25),
                    stack("overhead-triceps-extension-cable", 3, 12, 20))),
            new Day("Pull", List.of(
                    bodyweight("pull-up", 4, 8),
                    barbell("bent-over-row-barbell", 4, 8, 70),
                    stack("lat-pulldown-cable", 3, 10, 60),
                    stack("seated-row-cable", 3, 12, 55),
                    stack("face-pull-cable", 3, 15, 20),
                    barbell("bicep-curl-ez-bar", 3, 10, 30),
                    dumbbell("hammer-curl-dumbbell", 3, 12, 14))),
            new Day("Legs", List.of(
                    barbell("squat-barbell", 4, 6, 100),
                    barbell("romanian-deadlift-barbell", 3, 8, 90),
                    stack("leg-press-machine", 3, 12, 160),
                    stack("leg-extension-machine", 3, 12, 50),
                    stack("lying-leg-curl-machine", 3, 12, 40),
                    stack("standing-calf-raise-machine", 4, 12, 70),
                    bodyweight("hanging-leg-raise", 3, 12)))));

    static final Split UPPER_LOWER = new Split("Upper / Lower", 4, List.of(
            new Day("Upper A", List.of(
                    barbell("bench-press-barbell", 4, 5, 85),
                    barbell("bent-over-row-barbell", 4, 6, 75),
                    barbell("overhead-press-barbell", 3, 6, 50),
                    stack("lat-pulldown-cable", 3, 10, 60),
                    dumbbell("bicep-curl-dumbbell", 3, 10, 14),
                    stack("triceps-pushdown-cable", 3, 12, 30))),
            new Day("Lower A", List.of(
                    barbell("squat-barbell", 4, 5, 105),
                    barbell("romanian-deadlift-barbell", 3, 8, 90),
                    dumbbell("bulgarian-split-squat-dumbbell", 3, 10, 20),
                    stack("seated-leg-curl-machine", 3, 12, 40),
                    stack("seated-calf-raise-machine", 4, 15, 40),
                    stack("cable-crunch", 3, 15, 40))),
            new Day("Upper B", List.of(
                    barbell("overhead-press-barbell", 4, 6, 52.5),
                    bodyweight("pull-up", 4, 8),
                    dumbbell("incline-bench-press-dumbbell", 3, 10, 28),
                    stack("seated-row-cable", 3, 12, 55),
                    stack("lateral-raise-cable", 3, 15, 8),
                    barbell("skull-crusher-ez-bar", 3, 10, 30),
                    dumbbell("hammer-curl-dumbbell", 3, 12, 14))),
            new Day("Lower B", List.of(
                    barbell("deadlift-barbell", 3, 5, 140),
                    barbell("front-squat-barbell", 3, 6, 70),
                    barbell("hip-thrust-barbell", 3, 10, 100),
                    stack("leg-extension-machine", 3, 12, 50),
                    stack("lying-leg-curl-machine", 3, 12, 40),
                    stack("standing-calf-raise-machine", 4, 12, 70)))));

    static final Split FULL_BODY = new Split("Full Body", 3, List.of(
            new Day("Full Body A", List.of(
                    barbell("squat-barbell", 3, 5, 90),
                    barbell("bench-press-barbell", 3, 5, 75),
                    barbell("bent-over-row-barbell", 3, 8, 65),
                    dumbbell("lateral-raise-dumbbell", 2, 15, 10),
                    dumbbell("bicep-curl-dumbbell", 2, 12, 12))),
            new Day("Full Body B", List.of(
                    barbell("deadlift-barbell", 3, 5, 130),
                    barbell("overhead-press-barbell", 3, 6, 45),
                    stack("lat-pulldown-cable", 3, 10, 55),
                    stack("leg-press-machine", 3, 12, 150),
                    stack("triceps-pushdown-cable", 2, 12, 25))),
            new Day("Full Body C", List.of(
                    dumbbell("goblet-squat-dumbbell", 3, 10, 30),
                    dumbbell("incline-bench-press-dumbbell", 3, 10, 26),
                    bodyweight("pull-up", 3, 6),
                    dumbbell("romanian-deadlift-dumbbell", 3, 10, 30),
                    bodyweight("crunch", 3, 20)))));

    static final List<Split> ALL = List.of(PUSH_PULL_LEGS, UPPER_LOWER, FULL_BODY);

    private TrainingPlans() {
    }
}
