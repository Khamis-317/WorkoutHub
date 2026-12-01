package com.workouthub.common.web;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    @ParameterizedTest
    @CsvSource({
            "title, title",
            "postId, post_id",
            "exercises[0].exerciseId, exercises[0].exercise_id",
            "exercises[2].sets[10].weightKg, exercises[2].sets[10].weight_kg",
    })
    void translatesJavaPropertyPathsToJsonNames(String javaPath, String jsonPath) {
        assertThat(GlobalExceptionHandler.toJsonPath(javaPath)).isEqualTo(jsonPath);
    }
}
