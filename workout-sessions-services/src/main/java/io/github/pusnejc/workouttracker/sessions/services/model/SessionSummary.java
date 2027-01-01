package io.github.pusnejc.workouttracker.sessions.services.model;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SessionSummary(UUID id, OffsetDateTime startedAt, OffsetDateTime finishedAt) {
    public SessionStatus status() {
        return finishedAt == null ? SessionStatus.ACTIVE : SessionStatus.COMPLETED;
    }
}
