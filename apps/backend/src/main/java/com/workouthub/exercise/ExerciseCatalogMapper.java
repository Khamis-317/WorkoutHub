package com.workouthub.exercise;

import com.workouthub.exercise.api.ExerciseResponse;
import com.workouthub.exercise.api.MuscleResponse;
import com.workouthub.exercise.domain.Exercise;
import com.workouthub.exercise.domain.Muscle;
import com.workouthub.exercise.domain.MuscleRole;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(imports = MuscleRole.class)
interface ExerciseCatalogMapper {

    MuscleResponse toResponse(Muscle muscle);

    List<MuscleResponse> toMuscleResponses(List<Muscle> muscles);

    @Mapping(target = "primaryMuscleIds", expression = "java(exercise.muscleIds(MuscleRole.PRIMARY))")
    @Mapping(target = "secondaryMuscleIds", expression = "java(exercise.muscleIds(MuscleRole.SECONDARY))")
    ExerciseResponse toResponse(Exercise exercise);

    List<ExerciseResponse> toExerciseResponses(List<Exercise> exercises);
}
