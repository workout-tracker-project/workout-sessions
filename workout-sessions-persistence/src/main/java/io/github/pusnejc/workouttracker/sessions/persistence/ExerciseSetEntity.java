package io.github.pusnejc.workouttracker.sessions.persistence;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "exercise_set")
public class ExerciseSetEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_exercise_id", nullable = false)
    private SessionExerciseEntity sessionExercise;

    @Column(name = "weight_kg", nullable = false)
    private BigDecimal weightKg;

    @Column(nullable = false)
    private int reps;

    @Column(nullable = false)
    private int position;

    protected ExerciseSetEntity() {
    }

    public ExerciseSetEntity(UUID id, BigDecimal weightKg, int reps) {
        this.id = id;
        this.weightKg = weightKg;
        this.reps = reps;
    }

    public UUID getId() {
        return id;
    }

    public SessionExerciseEntity getSessionExercise() {
        return sessionExercise;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public int getReps() {
        return reps;
    }

    public int getPosition() {
        return position;
    }

    void setSessionExercise(SessionExerciseEntity sessionExercise) {
        this.sessionExercise = sessionExercise;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public void setReps(int reps) {
        this.reps = reps;
    }

    void setPosition(int position) {
        this.position = position;
    }
}
