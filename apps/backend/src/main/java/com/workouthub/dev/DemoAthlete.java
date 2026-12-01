package com.workouthub.dev;

import com.workouthub.dev.TrainingPlans.Split;

import java.time.ZoneId;

/** Who a demo user is and how they train. Drives {@link TrainingHistoryGenerator}. */
record DemoAthlete(
        String username,
        String firstName,
        String lastName,
        String country,
        ZoneId zone,
        String bio,
        Level level,
        Split split,
        int weeksOfHistory,
        double attendance,      // chance of showing up to a planned session
        double strengthFactor,  // individual variation around the level's typical weights
        int preferredHour       // local hour they usually train
) {

    enum Level {
        BEGINNER(0.6, 0.012, 0.8),
        INTERMEDIATE(1.0, 0.006, 1.0),
        ADVANCED(1.4, 0.0025, 1.3);

        final double weightFactor;
        final double gainPerSession;  // relative strength gain per exposure, before diminishing returns
        final double repFactor;       // for bodyweight movements

        Level(double weightFactor, double gainPerSession, double repFactor) {
            this.weightFactor = weightFactor;
            this.gainPerSession = gainPerSession;
            this.repFactor = repFactor;
        }
    }
}
