package io.github.pusnejc.workouttracker.sessions.services.model;

import java.util.List;

public record SessionPage(
        List<SessionSummary> sessions,
        int limit,
        int offset,
        int total) {
}
