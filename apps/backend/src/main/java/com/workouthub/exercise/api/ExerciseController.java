package com.workouthub.exercise.api;

import com.workouthub.exercise.ExerciseCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/exercises")
@RequiredArgsConstructor
@Tag(name = "Exercises", description = "The exercise and muscle catalog.")
class ExerciseController {

    private final ExerciseCatalogService catalogService;

    @GetMapping
    @Operation(summary = "Get the full exercise catalog",
            description = "All muscles and exercises with their muscle targets. Cache it on the client.")
    ExerciseCatalogResponse getCatalog() {
        return catalogService.getCatalog();
    }
}
