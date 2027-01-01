package io.github.pusnejc.workouttracker.sessions.persistence;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "workout_session")
public class SessionEntity {

    @Id
    private UUID id;

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "finished_at")
    private OffsetDateTime finishedAt;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<SessionExerciseEntity> exercises = new ArrayList<>();

    protected SessionEntity() {
    }

    public SessionEntity(UUID id, OffsetDateTime startedAt) {
        this.id = id;
        this.startedAt = startedAt;
    }

    public UUID getId() {
        return id;
    }

    public OffsetDateTime getStartedAt() {
        return startedAt;
    }

    public OffsetDateTime getFinishedAt() {
        return finishedAt;
    }

    public List<SessionExerciseEntity> getExercises() {
        return Collections.unmodifiableList(exercises);
    }

    public void complete(OffsetDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    public void addExercise(SessionExerciseEntity exercise) {
        int nextPosition = exercises.isEmpty() ? 0 : exercises.getLast().getPosition() + 1;
        exercise.setPosition(nextPosition);
        exercise.setSession(this);
        exercises.add(exercise);
    }

    public boolean removeExercise(UUID exerciseId) {
        return exercises.removeIf(e -> e.getId().equals(exerciseId));
    }
}