package com.workouthub.workout;

import com.workouthub.common.error.ConflictException;
import com.workouthub.workout.api.WorkoutUploadRequest;
import com.workouthub.workout.api.WorkoutUploadResponse;
import com.workouthub.workout.domain.Workout;
import com.workouthub.workout.domain.WorkoutRepository;
import com.workouthub.workout.history.ExerciseHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Accepts workouts logged offline on a device.
 *
 * <p><b>Idempotency:</b> the workout id is generated on the device. If a request with the same
 * id arrives again (the app retried after a timeout, say), nothing is written and the same
 * answer is returned with 200 instead of 201. The client can therefore retry blindly.
 */
@Service
@RequiredArgsConstructor
public class WorkoutUploadService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutUploadValidator validator;
    private final ExerciseHistoryService historyService;
    private final Clock clock;

    @Transactional
    public UploadResult upload(UUID userId, WorkoutUploadRequest request) {
        var existing = workoutRepository.findById(request.id());
        if (existing.isPresent()) {
            var workout = existing.get();
            if (!workout.isOwnedBy(userId)) {
                throw new ConflictException("Workout id %s is already in use.".formatted(request.id()));
            }
            return new UploadResult(toResponse(workout), false);
        }

        validator.validate(request);
        var workout = buildWorkout(userId, request);
        // Flush now so the history queries below (plain SQL, same transaction) can see the new rows.
        workoutRepository.saveAndFlush(workout);
        return new UploadResult(toResponse(workout), true);
    }

    private static Workout buildWorkout(UUID userId, WorkoutUploadRequest request) {
        var workout = Workout.log(request.id(), userId, request.performedAt(), request.durationMinutes());
        for (var exerciseEntry : request.exercises()) {
            var exercise = workout.addExercise(exerciseEntry.id(), exerciseEntry.exerciseId(), exerciseEntry.position());
            for (var set : exerciseEntry.sets()) {
                exercise.addSet(set.id(), set.position(), set.type(), set.reps(), set.weightKg());
            }
        }
        workout.publish(request.postId(), request.title(), request.caption(), request.visibility());
        return workout;
    }

    private WorkoutUploadResponse toResponse(Workout workout) {
        return new WorkoutUploadResponse(
                workout.getId(),
                OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS),
                workout.getTotalVolumeKg(),
                workout.getSetCount(),
                historyService.getHistoryWithoutLayouts(workout.getUserId(), workout.exerciseIds()));
    }

    /** @param created {@code true} if this call stored the workout, {@code false} if it already existed */
    public record UploadResult(WorkoutUploadResponse response, boolean created) {
    }
}
