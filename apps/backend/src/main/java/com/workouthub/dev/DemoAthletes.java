package com.workouthub.dev;

import com.workouthub.dev.DemoAthlete.Level;
import net.datafaker.Faker;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/** The cast of demo users: three fixed, well-known accounts plus generated ones. */
final class DemoAthletes {

    /** Shared password of every demo account (dev profile only). */
    static final String PASSWORD = "Password123!";

    private record Home(String country, String zone) {
    }

    private static final List<Home> HOMES = List.of(
            new Home("Egypt", "Africa/Cairo"), new Home("United Kingdom", "Europe/London"),
            new Home("United States", "America/New_York"), new Home("Germany", "Europe/Berlin"),
            new Home("United Arab Emirates", "Asia/Dubai"), new Home("Saudi Arabia", "Asia/Riyadh"),
            new Home("Canada", "America/Toronto"), new Home("Brazil", "America/Sao_Paulo"),
            new Home("India", "Asia/Kolkata"), new Home("Australia", "Australia/Sydney"));

    private static final List<String> BIOS = List.of(
            "Chasing a 200 kg deadlift.", "Hybrid athlete: lifting and running.", "Back in the gym after a long break.",
            "Bodybuilding enthusiast. Volume is king.", "Strength coach in training.", "Lifting before work, every day.",
            "Powerlifting meet in March.", "Just trying to get a little stronger every week.",
            "Calisthenics plus some barbell work.", "Physio-approved knees, finally squatting again.");

    static List<DemoAthlete> create(Random random, int extraAthletes) {
        var athletes = new ArrayList<DemoAthlete>();
        athletes.add(new DemoAthlete("demo", "Alex", "Rivera", "Egypt", ZoneId.of("Africa/Cairo"),
                "The main demo account: six months of push/pull/legs.",
                Level.INTERMEDIATE, TrainingPlans.PUSH_PULL_LEGS, 26, 0.85, 1.0, 18));
        athletes.add(new DemoAthlete("newbie", "Sara", "Ali", "United Arab Emirates", ZoneId.of("Asia/Dubai"),
                "Four weeks into my first program.",
                Level.BEGINNER, TrainingPlans.FULL_BODY, 4, 0.9, 1.0, 7));
        athletes.add(new DemoAthlete("veteran", "Marcus", "Webb", "United Kingdom", ZoneId.of("Europe/London"),
                "A year of upper/lower. Strong and consistent.",
                Level.ADVANCED, TrainingPlans.UPPER_LOWER, 52, 0.9, 1.05, 6));

        var faker = new Faker(Locale.ENGLISH, random);
        Set<String> usernames = new HashSet<>(athletes.stream().map(DemoAthlete::username).toList());
        for (int i = 0; i < extraAthletes; i++) {
            var firstName = faker.name().firstName();
            var lastName = faker.name().lastName();
            var home = HOMES.get(random.nextInt(HOMES.size()));
            athletes.add(new DemoAthlete(
                    uniqueUsername(firstName, lastName, random, usernames),
                    firstName,
                    lastName,
                    home.country(),
                    ZoneId.of(home.zone()),
                    BIOS.get(random.nextInt(BIOS.size())),
                    randomLevel(random),
                    TrainingPlans.ALL.get(random.nextInt(TrainingPlans.ALL.size())),
                    2 + random.nextInt(39),
                    0.6 + random.nextDouble() * 0.35,
                    0.85 + random.nextDouble() * 0.3,
                    6 + random.nextInt(15)));
        }
        return athletes;
    }

    private static String uniqueUsername(String first, String last, Random random, Set<String> taken) {
        var base = (first + "." + last).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9.]", "");
        base = base.substring(0, Math.min(base.length(), 26));
        String candidate;
        do {
            candidate = base + (10 + random.nextInt(90));
        } while (!taken.add(candidate));
        return candidate;
    }

    private static Level randomLevel(Random random) {
        double roll = random.nextDouble();
        return roll < 0.3 ? Level.BEGINNER : roll < 0.8 ? Level.INTERMEDIATE : Level.ADVANCED;
    }

    private DemoAthletes() {
    }
}
