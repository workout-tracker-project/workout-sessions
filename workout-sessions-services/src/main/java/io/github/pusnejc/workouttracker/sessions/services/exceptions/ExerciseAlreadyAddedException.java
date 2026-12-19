package io.github.pusnejc.workouttracker.sessions.services.exceptions;

import java.util.UUID;

public class ExerciseAlreadyAddedException extends ConflictException {
    public ExerciseAlreadyAddedException(UUID sessionId, UUID catalogueExerciseId) {
        super("EXERCISE_ALREADY_ADDED",
                "Exercise " + catalogueExerciseId + " is already in workout session " + sessionId + ".");
    }
}
