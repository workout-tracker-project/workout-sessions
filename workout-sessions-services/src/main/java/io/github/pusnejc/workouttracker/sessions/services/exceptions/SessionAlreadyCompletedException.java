package io.github.pusnejc.workouttracker.sessions.services.exceptions;

import java.util.UUID;

public class SessionAlreadyCompletedException extends ConflictException {
    public SessionAlreadyCompletedException(UUID sessionId) {
        super("SESSION_ALREADY_COMPLETED", "Workout session " + sessionId + " is already completed.");
    }
}
