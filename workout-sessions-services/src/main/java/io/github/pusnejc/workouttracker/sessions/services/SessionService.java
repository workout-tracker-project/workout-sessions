package io.github.pusnejc.workouttracker.sessions.services;

import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;

public interface SessionService {
    Session startSession();
    Session getSession(UUID id);
    void deleteSession(UUID id);
    SessionExercise addExercise(UUID sessionId, UUID catalogueExerciseId);
    void deleteExercise(UUID sessionId, UUID sessionExerciseId);
}
