package io.github.pusnejc.workouttracker.sessions.services;

import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.services.exceptions.ExerciseAlreadyAddedException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionAlreadyCompletedException;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus;

final class SessionRules {

    private SessionRules() {
    }

    static void ensureActive(Session session) {
        if (session.status() != SessionStatus.ACTIVE) {
            throw new SessionAlreadyCompletedException(session.id());
        }
    }

    static void checkCanAddExercise(Session session, UUID catalogueExerciseId) {
        ensureActive(session);
        boolean alreadyAdded = session.exercises().stream()
                .anyMatch(exercise -> exercise.catalogueExerciseId().equals(catalogueExerciseId));
        if (alreadyAdded) {
            throw new ExerciseAlreadyAddedException(session.id(), catalogueExerciseId);
        }
    }
}