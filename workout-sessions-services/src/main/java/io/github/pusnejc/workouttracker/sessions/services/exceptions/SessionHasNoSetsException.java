package io.github.pusnejc.workouttracker.sessions.services.exceptions;

import java.util.UUID;

public class SessionHasNoSetsException extends ConflictException {

    public SessionHasNoSetsException(UUID sessionId) {
        super("SESSION_HAS_NO_SETS",
                "Workout session " + sessionId + " cannot be completed because it has no logged sets.");
    }
}