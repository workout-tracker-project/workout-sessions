package io.github.pusnejc.workouttracker.sessions.services;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.services.exceptions.ActiveSessionExistsException;
import io.github.pusnejc.workouttracker.sessions.services.model.ExerciseSet;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionPage;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus;

public interface SessionDao {
    // reads
    Optional<Session> findById(UUID sessionId);
    Optional<Session> findByEntryId(UUID entryId);
    boolean existsActive();
    SessionPage findPage(SessionStatus status, LocalDate from, LocalDate to, int limit, int offset);
    
    // session
    /**
     * Stores a new active session.
     *
     * @throws ActiveSessionExistsException if another session is already active
     */
    Session create(Session session);
    Session complete(UUID sessionId, OffsetDateTime finishedAt);
    boolean delete(UUID sessionId);
    
    // exercise
    SessionExercise addExercise(UUID sessionId, SessionExercise exercise);
    boolean deleteExercise(UUID sessionId, UUID entryId);

    // set
    ExerciseSet addSet(UUID entryId, ExerciseSet set);
    ExerciseSet updateSet(UUID entryId, ExerciseSet set);
    boolean deleteSet(UUID entryId, UUID setId);
}
