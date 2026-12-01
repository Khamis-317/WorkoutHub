package com.workouthub.exercise.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/** Reference data, managed by Flyway migrations only. */
@Getter
@Entity
@Immutable
@Table(name = "muscles")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Muscle {

    @Id
    private Integer id;

    @Column(name = "slug", nullable = false, length = 50)
    private String slug;

    @Column(name = "name", nullable = false, length = 100)
    private String name;
}
