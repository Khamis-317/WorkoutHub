package com.workouthub.exercise;

import com.workouthub.support.ApiClient;
import com.workouthub.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class ExerciseCatalogApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void returnsSeededCatalogWithMuscleTargets() throws Exception {
        var user = new ApiClient(mvc).registerUser();

        new ApiClient(mvc).getJson("/api/v1/exercises", user.token())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.muscles", hasSize(19)))
                .andExpect(jsonPath("$.exercises.length()", greaterThanOrEqualTo(200)))
                .andExpect(jsonPath("$.exercises[*].primary_muscle_ids", everyItem(not(empty()))))
                .andExpect(jsonPath("$.exercises[?(@.slug == 'bench-press-barbell')].name").value("Bench Press (Barbell)"))
                .andExpect(jsonPath("$.exercises[?(@.slug == 'bench-press-barbell')].equipment").value("BARBELL"))
                .andExpect(jsonPath("$.exercises[?(@.slug == 'pull-up')].exercise_type").value("BODYWEIGHT_REPS"))
                .andExpect(jsonPath("$.muscles[0].name", is("Abductors")));
    }
}
