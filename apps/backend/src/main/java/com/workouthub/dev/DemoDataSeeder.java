package com.workouthub.dev;

import com.workouthub.identity.domain.User;
import com.workouthub.identity.domain.UserProfile;
import com.workouthub.identity.domain.UserProfileRepository;
import com.workouthub.identity.domain.UserRepository;
import com.workouthub.workout.domain.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Fills an empty development database with demo athletes and their training history, so
 * every screen and endpoint has realistic data from the first run.
 *
 * <p>Runs only with the {@code dev} profile, only when {@code workouthub.dev-data.enabled}
 * is true, and only if there are no users yet. To start over: {@code make db-reset}.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
class DemoDataSeeder implements ApplicationRunner {

    private final DevDataProperties properties;
    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final WorkoutRepository workoutRepository;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;
    private final JdbcClient jdbc;
    private final Clock clock;

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.enabled()) {
            return;
        }
        if (userRepository.count() > 0) {
            log.info("Demo data: database already has users, skipping seeding");
            return;
        }

        long startedAt = System.nanoTime();
        var random = new Random(properties.randomSeed());
        var generator = new TrainingHistoryGenerator(random, loadExerciseIds());
        var today = LocalDate.now(clock);
        // Hash once: bcrypt is deliberately slow, and every demo account shares the password.
        var passwordHash = passwordEncoder.encode(DemoAthletes.PASSWORD);

        int workouts = 0;
        int sets = 0;
        var athletes = DemoAthletes.create(random, properties.extraAthletes());
        for (var athlete : athletes) {
            // One transaction per athlete keeps the persistence context (and memory) small.
            var counts = transactionTemplate.execute(status -> {
                var user = userRepository.save(User.register(DemoIds.uuid(random), athlete.username(),
                        athlete.username() + "@example.com", passwordHash));
                profileRepository.save(UserProfile.builder()
                        .user(user)
                        .firstName(athlete.firstName())
                        .lastName(athlete.lastName())
                        .country(athlete.country())
                        .bio(athlete.bio())
                        .build());
                var history = generator.generate(athlete, user.getId(), today);
                workoutRepository.saveAll(history);
                return new int[]{history.size(), history.stream().mapToInt(w -> w.getSetCount()).sum()};
            });
            workouts += counts[0];
            sets += counts[1];
        }

        log.info("Demo data: seeded {} athletes, {} workouts, {} sets in {} ms. Log in as 'demo' / '{}'.",
                athletes.size(), workouts, sets, (System.nanoTime() - startedAt) / 1_000_000, DemoAthletes.PASSWORD);
    }

    private Map<String, Integer> loadExerciseIds() {
        return jdbc.sql("SELECT slug, id FROM exercises")
                .query((rs, rowNum) -> Map.entry(rs.getString("slug"), rs.getInt("id")))
                .list().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
