package com.workouthub.workout.history;

import com.workouthub.workout.domain.SetType;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Read-side SQL for exercise history.
 *
 * <p>Writes go through JPA (the {@code Workout} aggregate); these reads use plain SQL via
 * {@link JdbcClient} because they are reporting queries: PostgreSQL-specific
 * ({@code DISTINCT ON}), shaped exactly like the response, and never modified. Mapping them
 * to entities would only add overhead and hidden lazy-loading queries.
 */
@Repository
class ExerciseHistoryQueries {

    private static final RowMapper<SetRow> SET_ROW_MAPPER = (rs, rowNum) -> new SetRow(
            rs.getInt("exercise_id"),
            rs.getString("exercise_name"),
            rs.getInt("position"),
            SetType.valueOf(rs.getString("set_type")),
            rs.getInt("reps"),
            rs.getDouble("weight_kg"),
            rs.getObject("performed_at", OffsetDateTime.class));

    private final JdbcClient jdbc;

    ExerciseHistoryQueries(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * For each (exercise, position, set type) the user has ever logged, the most recent set.
     * {@code DISTINCT ON} keeps the first row of each group after sorting newest-first, so
     * this is one index-friendly pass instead of a correlated subquery per group.
     *
     * @param exerciseIds limit to these exercises, or {@code null} for all of them
     */
    List<SetRow> latestSetPerPositionAndType(UUID userId, @Nullable Collection<Integer> exerciseIds) {
        var exerciseFilter = exerciseIds == null ? "" : "AND we.exercise_id IN (:exerciseIds)";
        var sql = """
                SELECT DISTINCT ON (we.exercise_id, s.position, s.set_type)
                       we.exercise_id, e.name AS exercise_name,
                       s.position, s.set_type, s.reps, s.weight_kg, s.performed_at
                FROM workout_sets s
                JOIN workout_exercises we ON we.id = s.workout_exercise_id
                JOIN workouts w ON w.id = we.workout_id
                JOIN exercises e ON e.id = we.exercise_id
                WHERE w.user_id = :userId %s
                ORDER BY we.exercise_id, s.position, s.set_type, s.performed_at DESC, we.position DESC
                """.formatted(exerciseFilter);
        var spec = jdbc.sql(sql).param("userId", userId);
        if (exerciseIds != null) {
            spec = spec.param("exerciseIds", exerciseIds);
        }
        return spec.query(SET_ROW_MAPPER).list();
    }

    /** The sets from the most recent time each exercise was performed, in set order. */
    List<SetRow> lastSessionSets(UUID userId, Collection<Integer> exerciseIds) {
        return jdbc.sql("""
                        WITH latest AS (
                            SELECT DISTINCT ON (we.exercise_id) we.id, we.exercise_id
                            FROM workout_exercises we
                            JOIN workouts w ON w.id = we.workout_id
                            WHERE w.user_id = :userId AND we.exercise_id IN (:exerciseIds)
                            ORDER BY we.exercise_id, we.performed_at DESC, we.position DESC
                        )
                        SELECT latest.exercise_id, e.name AS exercise_name,
                               s.position, s.set_type, s.reps, s.weight_kg, s.performed_at
                        FROM latest
                        JOIN workout_sets s ON s.workout_exercise_id = latest.id
                        JOIN exercises e ON e.id = latest.exercise_id
                        ORDER BY latest.exercise_id, s.position
                        """)
                .param("userId", userId)
                .param("exerciseIds", exerciseIds)
                .query(SET_ROW_MAPPER)
                .list();
    }

    /**
     * Exercises in workouts that reached the server at or after {@code since}.
     *
     * <p>Filters on {@code created_at} (server time), not {@code performed_at} (device time):
     * a workout done offline on Monday but uploaded on Wednesday must still show up for a
     * device that last synced on Tuesday.
     */
    List<Integer> exerciseIdsSyncedSince(UUID userId, OffsetDateTime since) {
        return jdbc.sql("""
                        SELECT DISTINCT we.exercise_id
                        FROM workout_exercises we
                        JOIN workouts w ON w.id = we.workout_id
                        WHERE w.user_id = :userId AND w.created_at >= :since
                        """)
                .param("userId", userId)
                .param("since", since)
                .query(Integer.class)
                .list();
    }

    record SetRow(
            int exerciseId,
            String exerciseName,
            int position,
            SetType setType,
            int reps,
            double weightKg,
            OffsetDateTime performedAt
    ) {
    }
}
