package com.workouthub.exercise;

import com.workouthub.exercise.api.ExerciseCatalogResponse;
import com.workouthub.exercise.domain.ExerciseRepository;
import com.workouthub.exercise.domain.MuscleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExerciseCatalogService {

    private final MuscleRepository muscleRepository;
    private final ExerciseRepository exerciseRepository;
    private final ExerciseCatalogMapper mapper;

    /** Two queries in total, however large the catalog grows. */
    @Transactional(readOnly = true)
    public ExerciseCatalogResponse getCatalog() {
        return new ExerciseCatalogResponse(
                mapper.toMuscleResponses(muscleRepository.findAllByOrderByNameAsc()),
                mapper.toExerciseResponses(exerciseRepository.findAllByOrderByNameAsc()));
    }

    /** Which of these ids are not in the catalog (empty if all exist). One query. */
    @Transactional(readOnly = true)
    public Set<Integer> findUnknownExerciseIds(Collection<Integer> exerciseIds) {
        var unknown = new HashSet<>(exerciseIds);
        unknown.removeAll(exerciseRepository.findExistingIds(exerciseIds));
        return unknown;
    }
}
