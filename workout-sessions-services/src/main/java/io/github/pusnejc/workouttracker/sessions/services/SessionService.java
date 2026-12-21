package io.github.pusnejc.workouttracker.sessions.services;

import java.math.BigDecimal;
import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.services.model.ExerciseSet;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;

public interface SessionService {
    Session startSession();
    Session getSession(UUID id);
    Session completeSession(UUID id);
    void deleteSession(UUID id);
    SessionExercise addExercise(UUID sessionId, UUID catalogueExerciseId);
    void deleteExercise(UUID sessionId, UUID sessionExerciseId);
    ExerciseSet addSet(UUID entryId, BigDecimal weightKg, int reps);
    ExerciseSet editSet(UUID entryId, UUID setId, BigDecimal weightKg, Integer reps);
    void deleteSet(UUID entryId, UUID setId);
}
