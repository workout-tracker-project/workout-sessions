package io.github.pusnejc.workouttracker.sessions.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.services.model.ExerciseSet;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionPage;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus;

public interface SessionService {
    Session startSession();
    Session getSession(UUID id);
    SessionPage listSessions(SessionStatus status, LocalDate from, LocalDate to, int limit, int offset);
    Session completeSession(UUID id);
    void deleteSession(UUID id);
    SessionExercise addExercise(UUID sessionId, UUID catalogueExerciseId);
    void deleteExercise(UUID sessionId, UUID sessionExerciseId);
    ExerciseSet addSet(UUID entryId, BigDecimal weightKg, int reps);
    ExerciseSet editSet(UUID entryId, UUID setId, BigDecimal weightKg, Integer reps);
    void deleteSet(UUID entryId, UUID setId);
}
