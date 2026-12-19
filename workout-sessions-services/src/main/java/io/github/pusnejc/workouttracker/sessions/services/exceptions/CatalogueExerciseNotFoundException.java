package io.github.pusnejc.workouttracker.sessions.services.exceptions;

import java.util.UUID;

public class CatalogueExerciseNotFoundException extends RuntimeException {
    public CatalogueExerciseNotFoundException(UUID id) {
        super("No exercise found in Exercise Catalogue with ID " + id);
    }
}
