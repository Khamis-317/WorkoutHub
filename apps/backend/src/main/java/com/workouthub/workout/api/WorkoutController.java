package com.workouthub.workout.api;

import com.workouthub.identity.security.AuthenticatedUser;
import com.workouthub.workout.WorkoutUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workouts")
@RequiredArgsConstructor
@Tag(name = "Workouts", description = "Upload logged workouts and sync exercise history.")
class WorkoutController {

    private final WorkoutUploadService uploadService;

    @PostMapping
    @Operation(summary = "Upload a completed workout",
            description = "Idempotent: sending the same workout id again stores nothing and returns 200 "
                    + "with the same body. Safe to retry.")
    @ApiResponse(responseCode = "201", description = "Workout stored")
    @ApiResponse(responseCode = "200", description = "Workout was already stored (retry)")
    @ApiResponse(responseCode = "400", description = "Invalid fields")
    @ApiResponse(responseCode = "409", description = "Workout id belongs to another user")
    @ApiResponse(responseCode = "422", description = "Unknown exercise, duplicate positions/ids, or a future date")
    ResponseEntity<WorkoutUploadResponse> upload(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody WorkoutUploadRequest request
    ) {
        var result = uploadService.upload(user.id(), request);
        return ResponseEntity
                .status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.response());
    }
}
