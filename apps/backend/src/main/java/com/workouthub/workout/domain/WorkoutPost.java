package com.workouthub.workout.domain;

import com.workouthub.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * The social side of a workout: how it is presented in the feed and who may see it.
 * Tracking data stays on {@link Workout}; likes and comments will attach here.
 */
@Getter
@Entity
@Table(name = "workout_posts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkoutPost extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_id", nullable = false, unique = true)
    private Workout workout;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "caption", length = 2000)
    private String caption;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 20)
    private Visibility visibility;

    WorkoutPost(UUID id, Workout workout, String title, String caption, Visibility visibility) {
        super(id);
        this.workout = workout;
        this.title = title;
        this.caption = caption;
        this.visibility = visibility;
    }
}
