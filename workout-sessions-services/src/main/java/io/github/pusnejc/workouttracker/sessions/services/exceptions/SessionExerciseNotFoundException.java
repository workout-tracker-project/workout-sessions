package io.github.pusnejc.workouttracker.sessions.services.exceptions;

import java.util.UUID;

public class SessionExerciseNotFoundException extends ResourceNotFoundException {
    public SessionExerciseNotFoundException(UUID sessionId, UUID entryId) {
        super("No exercise entry with ID " + entryId + " found in workout session " + sessionId);
    }
}
