package com.workouthub.exercise.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * An exercise in the catalog ("Bench Press (Barbell)"). Reference data, managed by Flyway
 * migrations only. Not to be confused with {@code WorkoutExercise}, which is one
 * occurrence of an exercise inside a logged workout.
 */
@Getter
@Entity
@Immutable
@Table(name = "exercises")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Exercise {

    @Id
    private Integer id;

    @Column(name = "slug", nullable = false, length = 100)
    private String slug;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "equipment", nullable = false, length = 30)
    private Equipment equipment;

    @Enumerated(EnumType.STRING)
    @Column(name = "exercise_type", nullable = false, length = 30)
    private ExerciseType exerciseType;

    @Column(name = "instructions")
    private String instructions;

    @ElementCollection
    @CollectionTable(name = "exercise_muscles", joinColumns = @JoinColumn(name = "exercise_id"))
    private Set<MuscleTarget> muscles;

    /** Ids of the muscles this exercise works in the given role, in ascending order. */
    public List<Integer> muscleIds(MuscleRole role) {
        return muscles.stream()
                .filter(target -> target.role() == role)
                .map(MuscleTarget::muscleId)
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
