package com.workouthub.workout;

import com.jayway.jsonpath.JsonPath;
import com.workouthub.support.ApiClient;
import com.workouthub.support.ApiClient.RegisteredUser;
import com.workouthub.support.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class WorkoutSyncApiTest {

    /** Catalog ids are stable: V2 inserts the catalog in a fixed order. */
    private static final int BENCH_PRESS = 1;   // bench-press-barbell
    private static final int INCLINE_BENCH = 2; // incline-bench-press-barbell

    @Autowired
    MockMvc mvc;

    ApiClient api;
    RegisteredUser user;

    @BeforeEach
    void setUp() throws Exception {
        api = new ApiClient(mvc);
        user = api.registerUser();
    }

    @Test
    void uploadStoresWorkoutAndReturnsTotalsAndHistory() throws Exception {
        var workout = new WorkoutJson("2026-11-01T18:00:00+02:00")
                .exercise(BENCH_PRESS, set("WARMUP", 10, 40), set("NORMAL", 5, 100), set("NORMAL", 5, 100));

        api.postJson("/api/v1/workouts", workout.json(), user.token())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.workout_id", is(workout.id.toString())))
                .andExpect(jsonPath("$.total_volume_kg", is(1400.0)))
                .andExpect(jsonPath("$.set_count", is(3)))
                .andExpect(jsonPath("$.exercise_history", hasSize(1)))
                .andExpect(jsonPath("$.exercise_history[0].exercise_id", is(BENCH_PRESS)))
                .andExpect(jsonPath("$.exercise_history[0].max_position", is(3)))
                .andExpect(jsonPath("$.exercise_history[0].history_map", hasSize(3)))
                .andExpect(jsonPath("$.exercise_history[0].last_workout_layout").doesNotExist());
    }

    @Test
    void reUploadingTheSameWorkoutIsIdempotent() throws Exception {
        var workout = new WorkoutJson("2026-11-01T18:00:00Z").exercise(BENCH_PRESS, set("NORMAL", 5, 100));

        api.postJson("/api/v1/workouts", workout.json(), user.token()).andExpect(status().isCreated());
        api.postJson("/api/v1/workouts", workout.json(), user.token())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.set_count", is(1)));

        api.getJson("/api/v1/exercise-history", user.token())
                .andExpect(jsonPath("$.exercises[0].history_map", hasSize(1)));
    }

    @Test
    void anotherUserCannotClaimAnExistingWorkoutId() throws Exception {
        var workout = new WorkoutJson("2026-11-01T18:00:00Z").exercise(BENCH_PRESS, set("NORMAL", 5, 100));
        api.postJson("/api/v1/workouts", workout.json(), user.token()).andExpect(status().isCreated());

        var intruder = api.registerUser();
        api.postJson("/api/v1/workouts", workout.json(), intruder.token())
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsUnknownExercisesDuplicatePositionsAndFutureDates() throws Exception {
        api.postJson("/api/v1/workouts",
                        new WorkoutJson("2026-11-01T18:00:00Z").exercise(999_999, set("NORMAL", 5, 100)).json(), user.token())
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code", is("invalid_request")));

        var duplicatePositions = new WorkoutJson("2026-11-01T18:00:00Z")
                .exerciseAt(1, BENCH_PRESS, set("NORMAL", 5, 100))
                .exerciseAt(1, INCLINE_BENCH, set("NORMAL", 8, 60));
        api.postJson("/api/v1/workouts", duplicatePositions.json(), user.token())
                .andExpect(status().is(422));

        var future = OffsetDateTime.now().plusDays(3).toString();
        api.postJson("/api/v1/workouts", new WorkoutJson(future).exercise(BENCH_PRESS, set("NORMAL", 5, 100)).json(), user.token())
                .andExpect(status().is(422));
    }

    @Test
    void historyKeepsTheMostRecentSetPerPositionAndType() throws Exception {
        upload(new WorkoutJson("2026-10-01T18:00:00Z").exercise(BENCH_PRESS, set("NORMAL", 5, 90), set("NORMAL", 5, 90), set("DROP", 12, 60)));
        upload(new WorkoutJson("2026-10-08T18:00:00Z").exercise(BENCH_PRESS, set("NORMAL", 5, 95), set("NORMAL", 4, 95)));

        api.getJson("/api/v1/exercise-history", user.token())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exercises", hasSize(1)))
                .andExpect(jsonPath("$.exercises[0].max_position", is(3)))
                .andExpect(jsonPath("$.exercises[0].last_performed_at", is("2026-10-08T18:00:00Z")))
                // positions 1-2 come from the newer workout, the old drop set is still remembered
                .andExpect(jsonPath("$.exercises[0].history_map[*].weight_kg", contains(95.0, 95.0, 60.0)))
                .andExpect(jsonPath("$.exercises[0].history_map[*].set_type", contains("NORMAL", "NORMAL", "DROP")))
                // the layout is exactly the last session
                .andExpect(jsonPath("$.exercises[0].last_workout_layout[*].reps", contains(5, 4)));
    }

    @Test
    void deltaSyncUsesServerReceiveTimeNotWorkoutTime() throws Exception {
        upload(new WorkoutJson("2026-10-01T18:00:00Z").exercise(BENCH_PRESS, set("NORMAL", 5, 90)));
        var firstSync = api.getJson("/api/v1/exercise-history", user.token()).andReturn().getResponse().getContentAsString();
        String syncedAt = JsonPath.read(firstSync, "$.synced_at");

        // Nothing new yet
        api.getJson("/api/v1/exercise-history?since=" + syncedAt, user.token())
                .andExpect(jsonPath("$.exercises", hasSize(0)));

        // A workout performed *before* the last sync but uploaded after it (logged offline)
        upload(new WorkoutJson("2026-09-01T18:00:00Z").exercise(INCLINE_BENCH, set("NORMAL", 10, 30)));

        api.getJson("/api/v1/exercise-history?since=" + syncedAt, user.token())
                .andExpect(jsonPath("$.exercises", hasSize(1)))
                .andExpect(jsonPath("$.exercises[0].exercise_id", is(INCLINE_BENCH)))
                .andExpect(jsonPath("$.exercises[0].last_workout_layout", hasSize(1)));
    }

    @Test
    void historyIsPrivateToEachUser() throws Exception {
        upload(new WorkoutJson("2026-10-01T18:00:00Z").exercise(BENCH_PRESS, set("NORMAL", 5, 90)));
        var someoneElse = api.registerUser();

        api.getJson("/api/v1/exercise-history", someoneElse.token())
                .andExpect(jsonPath("$.exercises", hasSize(0)))
                .andExpect(jsonPath("$.synced_at", notNullValue()));
    }

    private void upload(WorkoutJson workout) throws Exception {
        api.postJson("/api/v1/workouts", workout.json(), user.token()).andExpect(status().isCreated());
    }

    private static String set(String type, int reps, double weightKg) {
        return """
                {"id": "%s", "position": %%d, "type": "%s", "reps": %d, "weight_kg": %s}""".formatted(UUID.randomUUID(), type, reps, weightKg);
    }

    /** Builds an upload body with fresh ids; positions are assigned in order. */
    private static final class WorkoutJson {

        final UUID id = UUID.randomUUID();
        final String performedAt;
        final List<String> exercises = new ArrayList<>();

        WorkoutJson(String performedAt) {
            this.performedAt = performedAt;
        }

        WorkoutJson exercise(int exerciseId, String... sets) {
            return exerciseAt(exercises.size() + 1, exerciseId, sets);
        }

        WorkoutJson exerciseAt(int position, int exerciseId, String... sets) {
            var numberedSets = new ArrayList<String>();
            for (int i = 0; i < sets.length; i++) {
                numberedSets.add(sets[i].formatted(i + 1));
            }
            exercises.add("""
                    {"id": "%s", "exercise_id": %d, "position": %d, "sets": [%s]}""".formatted(
                    UUID.randomUUID(), exerciseId, position, String.join(",", numberedSets)));
            return this;
        }

        String json() {
            return """
                    {"id": "%s", "post_id": "%s", "title": "Test workout", "visibility": "PRIVATE",
                     "performed_at": "%s", "duration_minutes": 60, "exercises": [%s]}
                    """.formatted(id, UUID.nameUUIDFromBytes(id.toString().getBytes()), performedAt,
                    exercises.stream().collect(Collectors.joining(",")));
        }
    }
}
