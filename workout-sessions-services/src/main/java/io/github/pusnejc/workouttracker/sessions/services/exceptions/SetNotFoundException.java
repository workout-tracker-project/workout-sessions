package io.github.pusnejc.workouttracker.sessions.services.exceptions;

import java.util.UUID;

public class SetNotFoundException extends ResourceNotFoundException {
    public SetNotFoundException(UUID entryId, UUID setId) {
        super("No set with ID " + setId + " found in exercise entry " + entryId);
    }
}
