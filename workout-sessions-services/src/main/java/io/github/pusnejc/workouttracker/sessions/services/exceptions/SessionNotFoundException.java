package io.github.pusnejc.workouttracker.sessions.services.exceptions;

import java.util.UUID;

public class SessionNotFoundException extends RuntimeException {
    public SessionNotFoundException(UUID id) {
        super("No workout session found with ID " + id);
    }
}
