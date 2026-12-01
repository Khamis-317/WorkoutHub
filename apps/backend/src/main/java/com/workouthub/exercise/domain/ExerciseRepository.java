package com.workouthub.exercise.domain;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface ExerciseRepository extends JpaRepository<Exercise, Integer> {

    /** The whole catalog with muscle targets loaded in the same query (no N+1). */
    @EntityGraph(attributePaths = "muscles")
    List<Exercise> findAllByOrderByNameAsc();

    @Query("select e.id from Exercise e where e.id in :ids")
    Set<Integer> findExistingIds(Collection<Integer> ids);
}
