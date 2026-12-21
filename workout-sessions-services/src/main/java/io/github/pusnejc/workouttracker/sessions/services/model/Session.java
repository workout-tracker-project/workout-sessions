package io.github.pusnejc.workouttracker.sessions.services.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record Session(UUID id, OffsetDateTime startedAt, OffsetDateTime finishedAt, List<SessionExercise> exercises) {

    public SessionStatus status() {
        return finishedAt == null ? SessionStatus.ACTIVE : SessionStatus.COMPLETED;
    }

    public Session complete(OffsetDateTime finishedAt) {
        return new Session(id, startedAt, finishedAt, exercises);
    }

    public Session withExercise(SessionExercise updated) {
        return new Session(id, startedAt, finishedAt,
                exercises.stream()
                        .map(e -> e.id().equals(updated.id()) ? updated : e)
                        .toList());
    }
}
