package com.workouthub.exercise.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MuscleRepository extends JpaRepository<Muscle, Integer> {

    List<Muscle> findAllByOrderByNameAsc();
}
