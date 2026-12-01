package com.workouthub.workout;

import com.workouthub.common.error.InvalidRequestException;
import com.workouthub.exercise.ExerciseCatalogService;
import com.workouthub.workout.api.WorkoutUploadRequest;
import com.workouthub.workout.api.WorkoutUploadRequest.ExerciseEntry;
import com.workouthub.workout.api.WorkoutUploadRequest.SetEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

/**
 * Business rules for an upload that Bean Validation annotations cannot express because
 * they span several fields or need the database.
 */
@Component
@RequiredArgsConstructor
class WorkoutUploadValidator {

    /** Device clocks drift; allow some slack before calling a timestamp "in the future". */
    private static final Duration MAX_CLOCK_SKEW = Duration.ofHours(24);

    private final ExerciseCatalogService exerciseCatalog;
    private final Clock clock;

    void validate(WorkoutUploadRequest request) {
        if (request.performedAt().isAfter(OffsetDateTime.now(clock).plus(MAX_CLOCK_SKEW))) {
            throw new InvalidRequestException("performedAt is in the future.");
        }
        requireDistinct(request.exercises(), ExerciseEntry::position, "Exercise positions must be unique within a workout.");
        for (var exercise : request.exercises()) {
            requireDistinct(exercise.sets(), SetEntry::position,
                    "Set positions must be unique within an exercise (exercise %s).".formatted(exercise.id()));
        }
        requireDistinct(allIds(request), Function.identity(), "Every id in the request must be unique.");

        var unknown = exerciseCatalog.findUnknownExerciseIds(
                request.exercises().stream().map(ExerciseEntry::exerciseId).distinct().toList());
        if (!unknown.isEmpty()) {
            throw new InvalidRequestException("Unknown exercise id(s): %s.".formatted(unknown.stream().sorted().toList()));
        }
    }

    private static List<UUID> allIds(WorkoutUploadRequest request) {
        var ids = new ArrayList<UUID>();
        ids.add(request.id());
        ids.add(request.postId());
        for (var exercise : request.exercises()) {
            ids.add(exercise.id());
            exercise.sets().forEach(set -> ids.add(set.id()));
        }
        return ids;
    }

    private static <T, K> void requireDistinct(List<T> items, Function<T, K> key, String message) {
        var seen = new HashSet<K>();
        for (var item : items) {
            if (!seen.add(key.apply(item))) {
                throw new InvalidRequestException(message);
            }
        }
    }
}
