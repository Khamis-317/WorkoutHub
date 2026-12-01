package com.workouthub.workout.history;

import com.workouthub.workout.api.ExerciseHistory;
import com.workouthub.workout.api.ExerciseHistoryResponse;
import com.workouthub.workout.api.SetSnapshot;
import com.workouthub.workout.history.ExerciseHistoryQueries.SetRow;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Builds the per-exercise history the mobile app uses to pre-fill new sets.
 *
 * <p>Query budget, independent of how many exercises the user has:
 * full sync = 2 queries, delta sync = 3, delta with nothing new = 1.
 */
@Service
@RequiredArgsConstructor
public class ExerciseHistoryService {

    private final ExerciseHistoryQueries queries;
    private final Clock clock;

    /**
     * @param since {@code null} for a full sync (fresh install), otherwise the {@code syncedAt}
     *              of the previous response for a delta sync
     */
    @Transactional(readOnly = true)
    public ExerciseHistoryResponse getHistory(UUID userId, @Nullable OffsetDateTime since) {
        // Take the timestamp *before* reading, so nothing written during this request can
        // fall into the gap between this sync and the next one.
        var syncedAt = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);

        Collection<Integer> exerciseIds = null;
        if (since != null) {
            exerciseIds = queries.exerciseIdsSyncedSince(userId, since);
            if (exerciseIds.isEmpty()) {
                return new ExerciseHistoryResponse(syncedAt, List.of());
            }
        }

        var historyRows = queries.latestSetPerPositionAndType(userId, exerciseIds);
        if (historyRows.isEmpty()) {
            return new ExerciseHistoryResponse(syncedAt, List.of());
        }
        var performedIds = historyRows.stream().map(SetRow::exerciseId).distinct().toList();
        var layouts = groupByExercise(queries.lastSessionSets(userId, performedIds));

        return new ExerciseHistoryResponse(syncedAt, assemble(historyRows, layouts));
    }

    /** History for specific exercises without the last-workout layout (used after an upload). */
    @Transactional(readOnly = true)
    public List<ExerciseHistory> getHistoryWithoutLayouts(UUID userId, Collection<Integer> exerciseIds) {
        if (exerciseIds.isEmpty()) {
            return List.of();
        }
        return assemble(queries.latestSetPerPositionAndType(userId, exerciseIds), null);
    }

    private static List<ExerciseHistory> assemble(List<SetRow> historyRows,
                                                  @Nullable Map<Integer, List<SetRow>> layouts) {
        return groupByExercise(historyRows).entrySet().stream()
                .map(entry -> toExerciseHistory(entry.getKey(), entry.getValue(),
                        layouts == null ? null : layouts.getOrDefault(entry.getKey(), List.of())))
                .sorted(Comparator.comparing(ExerciseHistory::lastPerformedAt).reversed())
                .toList();
    }

    private static ExerciseHistory toExerciseHistory(int exerciseId, List<SetRow> rows, @Nullable List<SetRow> layoutRows) {
        var lastPerformedAt = rows.stream().map(SetRow::performedAt).max(Comparator.naturalOrder()).orElseThrow();
        // Every position ever logged appears in the history map, so its max is the max ever.
        var maxPosition = rows.stream().mapToInt(SetRow::position).max().orElseThrow();
        return new ExerciseHistory(
                exerciseId,
                rows.getFirst().exerciseName(),
                lastPerformedAt,
                maxPosition,
                toSnapshots(rows),
                layoutRows == null ? null : toSnapshots(layoutRows));
    }

    private static List<SetSnapshot> toSnapshots(List<SetRow> rows) {
        return rows.stream()
                .map(row -> new SetSnapshot(row.position(), row.setType(), row.reps(), row.weightKg()))
                .toList();
    }

    private static Map<Integer, List<SetRow>> groupByExercise(List<SetRow> rows) {
        return rows.stream().collect(Collectors.groupingBy(SetRow::exerciseId, LinkedHashMap::new, Collectors.toList()));
    }
}
