package io.github.pusnejc.workouttracker.sessions.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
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
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionHasNoSetsException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SetNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.model.ExerciseSet;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionPage;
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
        return findSessionById(id);
    }

    @Override
    public SessionPage listSessions(SessionStatus status, LocalDate from, LocalDate to, int limit, int offset) {
        List<Session> filteredSessions = sessionsById.values().stream()
                .filter(session -> session.status() == status)
                .filter(session -> from == null || !session.startedAt().toLocalDate().isBefore(from))
                .filter(session -> to == null || !session.startedAt().toLocalDate().isAfter(to))
                .sorted(Comparator.comparing(Session::startedAt).reversed().thenComparing(Session::id))
                .toList();

        int total = filteredSessions.size();
        List<Session> paginatedSessions = filteredSessions.stream()
                .skip(offset)
                .limit(limit)
                .toList();

        return new SessionPage(paginatedSessions, limit, offset, total);
    }

    @Override
    public synchronized Session completeSession(UUID id) {
        Session session = findSessionById(id);
        ensureActive(session);

        boolean hasSets = session.exercises().stream()
                .anyMatch(exercise -> !exercise.sets().isEmpty());
        if (!hasSets) {
            throw new SessionHasNoSetsException(id);
        }

        Session newSession = session.complete(OffsetDateTime.now(ZoneOffset.UTC));
        sessionsById.put(session.id(), newSession);
        return newSession;
    }

    @Override
    public synchronized void deleteSession(UUID id) {
        if (sessionsById.remove(id) == null) {
            throw new SessionNotFoundException(id);
        }
    }

    @Override
    public synchronized SessionExercise addExercise(UUID sessionId, UUID catalogueExerciseId) {
        Session session = findSessionById(sessionId);
        ensureActive(session);

        boolean alreadyAdded = session.exercises().stream()
                .anyMatch(exercise -> exercise.catalogueExerciseId().equals(catalogueExerciseId));
        if (alreadyAdded) {
            throw new ExerciseAlreadyAddedException(sessionId, catalogueExerciseId);
        }

        CatalogueExercise catalogueExercise = catalogueLookup.getExercise(catalogueExerciseId);
        SessionExercise sessionExercise = new SessionExercise(UUID.randomUUID(), catalogueExerciseId,
                catalogueExercise.name(), List.of());

        List<SessionExercise> newExercises = new ArrayList<>(session.exercises());
        newExercises.add(sessionExercise);
        Session newSession = new Session(session.id(), session.startedAt(), session.finishedAt(),
                List.copyOf(newExercises));
        sessionsById.put(sessionId, newSession);

        return sessionExercise;
    }

    @Override
    public synchronized void deleteExercise(UUID sessionId, UUID entryId) {
        Session session = findSessionById(sessionId);

        List<SessionExercise> exercises = new ArrayList<>(session.exercises());
        boolean removed = exercises.removeIf(exercise -> exercise.id().equals(entryId));
        if (!removed) {
            throw new SessionExerciseNotFoundException(sessionId, entryId);
        }
        Session newSession = new Session(session.id(), session.startedAt(), session.finishedAt(),
                List.copyOf(exercises));
        sessionsById.put(sessionId, newSession);
    }

    @Override
    public synchronized ExerciseSet addSet(UUID entryId, BigDecimal weightKg, int reps) {
        Session session = findSessionByEntry(entryId);
        ensureActive(session);

        SessionExercise entry = findEntry(session, entryId);
        ExerciseSet set = new ExerciseSet(UUID.randomUUID(), weightKg, reps);

        List<ExerciseSet> newSets = new ArrayList<>(entry.sets());
        newSets.add(set);

        Session newSession = session.withExercise(entry.withSets(newSets));
        sessionsById.put(session.id(), newSession);
        return set;
    }

    @Override
    public synchronized ExerciseSet editSet(UUID entryId, UUID setId, BigDecimal weightKg, Integer reps) {
        Session session = findSessionByEntry(entryId);
        SessionExercise entry = findEntry(session, entryId);

        ExerciseSet setToEdit = entry.sets().stream()
                .filter(set -> set.id().equals(setId))
                .findFirst()
                .orElseThrow(() -> new SetNotFoundException(entryId, setId));
        ExerciseSet editedSet = new ExerciseSet(setToEdit.id(),
                weightKg != null ? weightKg : setToEdit.weightKg(),
                reps != null ? reps : setToEdit.reps());

        List<ExerciseSet> newSets = entry.sets().stream()
                .map(set -> set.id().equals(setId) ? editedSet : set)
                .toList();
        Session newSession = session.withExercise(entry.withSets(newSets));
        sessionsById.put(session.id(), newSession);

        return editedSet;
    }

    @Override
    public synchronized void deleteSet(UUID entryId, UUID setId) {
        Session session = findSessionByEntry(entryId);
        SessionExercise entry = findEntry(session, entryId);

        List<ExerciseSet> newSets = new ArrayList<>(entry.sets());
        boolean removed = newSets.removeIf(set -> set.id().equals(setId));
        if (!removed) {
            throw new SetNotFoundException(entryId, setId);
        }

        Session newSession = session.withExercise(entry.withSets(newSets));
        sessionsById.put(session.id(), newSession);
    }

    private Session findSessionById(UUID sessionId) {
        Session session = sessionsById.get(sessionId);
        if (session == null) {
            throw new SessionNotFoundException(sessionId);
        }
        return session;
    }

    private static void ensureActive(Session session) {
        if (session.status() != SessionStatus.ACTIVE) {
            throw new SessionAlreadyCompletedException(session.id());
        }
    }

    private Session findSessionByEntry(UUID entryId) {
        return sessionsById.values().stream()
                .filter(session -> session.exercises().stream().anyMatch(exercise -> exercise.id().equals(entryId)))
                .findFirst()
                .orElseThrow(() -> new SessionExerciseNotFoundException(entryId));
    }

    private static SessionExercise findEntry(Session session, UUID entryId) {
        return session.exercises().stream()
                .filter(exercise -> exercise.id().equals(entryId))
                .findFirst()
                .orElseThrow(() -> new SessionExerciseNotFoundException(session.id(), entryId));
    }
}
