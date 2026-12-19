package io.github.pusnejc.workouttracker.sessions.services;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import io.github.pusnejc.workouttracker.sessions.services.catalogue.CatalogueExercise;
import io.github.pusnejc.workouttracker.sessions.services.catalogue.CatalogueLookup;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.ActiveSessionExistsException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.ExerciseAlreadyAddedException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionAlreadyCompletedException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionExerciseNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class InMemorySessionService implements SessionService {

    private final Map<UUID, Session> sessionsById = new ConcurrentHashMap<>();

    private final CatalogueLookup catalogueLookup;

    @Inject
    public InMemorySessionService(CatalogueLookup catalogueLookup) {
        this.catalogueLookup = catalogueLookup;
    }

    @Override
    public synchronized Session startSession() {
        boolean hasActive = sessionsById.values().stream()
                .anyMatch(session -> session.status() == SessionStatus.ACTIVE);
        if (hasActive) {
            throw new ActiveSessionExistsException();
        }
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(ZoneOffset.UTC), null, List.of());
        sessionsById.put(session.id(), session);
        return session;
    }

    @Override
    public Session getSession(UUID id) {
        Session session = sessionsById.get(id);
        if (session == null) {
            throw new SessionNotFoundException(id);
        }
        return session;
    }

    @Override
    public synchronized void deleteSession(UUID id) {
        if (sessionsById.remove(id) == null) {
            throw new SessionNotFoundException(id);
        }
    }

    @Override
    public synchronized SessionExercise addExercise(UUID sessionId, UUID catalogueExerciseId) {
        Session session = sessionsById.get(sessionId);
        if (session == null) {
            throw new SessionNotFoundException(sessionId);
        }

        if (session.status() != SessionStatus.ACTIVE) {
            throw new SessionAlreadyCompletedException(sessionId);
        }

        boolean alreadyAdded = session.exercises().stream()
                .anyMatch(exercise -> exercise.catalogueExerciseId().equals(catalogueExerciseId));
        if (alreadyAdded) {
            throw new ExerciseAlreadyAddedException(sessionId, catalogueExerciseId);
        }

        CatalogueExercise catalogueExercise = catalogueLookup.getExercise(catalogueExerciseId);
        SessionExercise sessionExercise = new SessionExercise(UUID.randomUUID(), catalogueExerciseId,
                catalogueExercise.name());

        List<SessionExercise> newExercises = new ArrayList<>(session.exercises());
        newExercises.add(sessionExercise);
        Session newSession = new Session(session.id(), session.startedAt(), session.finishedAt(),
                List.copyOf(newExercises));
        sessionsById.put(sessionId, newSession);

        return sessionExercise;
    }

    @Override
    public synchronized void deleteExercise(UUID sessionId, UUID entryId) {
        Session session = sessionsById.get(sessionId);
        if (session == null) {
            throw new SessionNotFoundException(sessionId);
        }

        List<SessionExercise> exercises = new ArrayList<>(session.exercises());
        boolean removed = exercises.removeIf(exercise -> exercise.id().equals(entryId));
        if (!removed) {
            throw new SessionExerciseNotFoundException(sessionId, entryId);
        }
        Session newSession = new Session(session.id(), session.startedAt(), session.finishedAt(),
                List.copyOf(exercises));
        sessionsById.put(sessionId, newSession);
    }

}
