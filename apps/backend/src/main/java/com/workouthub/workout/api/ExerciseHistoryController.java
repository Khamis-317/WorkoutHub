package com.workouthub.workout.api;

import com.workouthub.identity.security.AuthenticatedUser;
import com.workouthub.workout.history.ExerciseHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/v1/exercise-history")
@RequiredArgsConstructor
@Tag(name = "Workouts", description = "Upload logged workouts and sync exercise history.")
class ExerciseHistoryController {

    private final ExerciseHistoryService historyService;

    @GetMapping
    @Operation(summary = "Get exercise history for pre-filling sets",
            description = "Without 'since': full history (fresh install). With 'since': only exercises "
                    + "that received new workouts since that time (delta sync).")
    ExerciseHistoryResponse getHistory(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Parameter(description = "The syncedAt of your previous response.", example = "2026-11-30T18:30:00Z")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @Nullable OffsetDateTime since
    ) {
        return historyService.getHistory(user.id(), since);
    }
}
