package io.github.pusnejc.workouttracker.sessions.persistence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "session_exercise")
public class SessionExerciseEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private SessionEntity session;

    @Column(name = "catalogue_exercise_id", nullable = false)
    private UUID catalogueExerciseId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int position;

    @OneToMany(mappedBy = "sessionExercise", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<ExerciseSetEntity> sets = new ArrayList<>();

    protected SessionExerciseEntity() {
    }

    public SessionExerciseEntity(UUID id, UUID catalogueExerciseId, String name) {
        this.id = id;
        this.catalogueExerciseId = catalogueExerciseId;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public SessionEntity getSession() {
        return session;
    }

    public UUID getCatalogueExerciseId() {
        return catalogueExerciseId;
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    public List<ExerciseSetEntity> getSets() {
        return Collections.unmodifiableList(sets);
    }

    void setSession(SessionEntity session) {
        this.session = session;
    }

    void setPosition(int position) {
        this.position = position;
    }

    public void addSet(ExerciseSetEntity set) {
        int nextPosition = sets.isEmpty() ? 0 : sets.getLast().getPosition() + 1;
        set.setPosition(nextPosition);
        set.setSessionExercise(this);
        sets.add(set);
    }

    public boolean removeSet(UUID setId) {
        return sets.removeIf(set -> set.getId().equals(setId));
    }
}
