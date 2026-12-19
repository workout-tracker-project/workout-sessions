package io.github.pusnejc.workouttracker.sessions.services.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record Session(UUID id, OffsetDateTime startedAt, OffsetDateTime finishedAt, List<SessionExercise> exercises) {
    
    public SessionStatus status() {
        return finishedAt == null ? SessionStatus.ACTIVE : SessionStatus.COMPLETED;
    }
}
