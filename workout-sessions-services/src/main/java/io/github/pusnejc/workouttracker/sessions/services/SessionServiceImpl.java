package io.github.pusnejc.workouttracker.sessions.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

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
import jakarta.transaction.Transactional;

@ApplicationScoped
public class SessionServiceImpl implements SessionService {

    private final SessionDao sessionDao;
    private final CatalogueLookup catalogueLookup;

    @Inject
    public SessionServiceImpl(CatalogueLookup catalogueLookup, SessionDao sessionDao) {
        this.catalogueLookup = catalogueLookup;
        this.sessionDao = sessionDao;
    }

    @Override
    @Transactional
    public Session startSession() {
        if (sessionDao.existsActive()) {
            throw new ActiveSessionExistsException();
        }

        Session session = new Session(UUID.randomUUID(),
                OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS), null, List.of());

        return sessionDao.create(session);
    }

    @Override
    public Session getSession(UUID id) {
        return findSessionById(id);
    }

    @Override
    public SessionPage listSessions(SessionStatus status, LocalDate from, LocalDate to, int limit, int offset) {
        return sessionDao.findPage(status, from, to, limit, offset);
    }

    @Override
    @Transactional
    public Session completeSession(UUID id) {
        Session session = findSessionById(id);
        ensureActive(session);

        boolean hasSets = session.exercises().stream()
                .anyMatch(exercise -> !exercise.sets().isEmpty());
        if (!hasSets) {
            throw new SessionHasNoSetsException(id);
        }

        return sessionDao.complete(id, OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS));
    }

    @Override
    @Transactional
    public void deleteSession(UUID id) {
        if (!sessionDao.delete(id)) {
            throw new SessionNotFoundException(id);
        }
    }

    @Override
    @Transactional
    public SessionExercise addExercise(UUID sessionId, UUID catalogueExerciseId) {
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

        return sessionDao.addExercise(sessionId, sessionExercise);
    }

    @Override
    @Transactional
    public void deleteExercise(UUID sessionId, UUID entryId) {
        findSessionById(sessionId);
        if (!sessionDao.deleteExercise(sessionId, entryId)) {
            throw new SessionExerciseNotFoundException(sessionId, entryId);
        }
    }

    @Override
    @Transactional
    public ExerciseSet addSet(UUID entryId, BigDecimal weightKg, int reps) {
        Session session = findSessionByEntry(entryId);
        ensureActive(session);

        ExerciseSet set = new ExerciseSet(UUID.randomUUID(), weightKg, reps);
        return sessionDao.addSet(entryId, set);
    }

    @Override
    @Transactional
    public ExerciseSet editSet(UUID entryId, UUID setId, BigDecimal weightKg, Integer reps) {
        Session session = findSessionByEntry(entryId);
        SessionExercise entry = findEntry(session, entryId);

        ExerciseSet setToEdit = entry.sets().stream()
                .filter(set -> set.id().equals(setId))
                .findFirst()
                .orElseThrow(() -> new SetNotFoundException(entryId, setId));

        ExerciseSet editedSet = new ExerciseSet(setToEdit.id(),
                weightKg != null ? weightKg : setToEdit.weightKg(),
                reps != null ? reps : setToEdit.reps());

        return sessionDao.updateSet(entryId, editedSet);
    }

    @Override
    @Transactional
    public void deleteSet(UUID entryId, UUID setId) {
        findSessionByEntry(entryId);
        if (!sessionDao.deleteSet(entryId, setId)) {
            throw new SetNotFoundException(entryId, setId);
        }
    }

    private Session findSessionById(UUID sessionId) {
        return sessionDao.findById(sessionId).orElseThrow(() -> new SessionNotFoundException(sessionId));
    }

    private static void ensureActive(Session session) {
        if (session.status() != SessionStatus.ACTIVE) {
            throw new SessionAlreadyCompletedException(session.id());
        }
    }

    private Session findSessionByEntry(UUID entryId) {
        return sessionDao.findByEntryId(entryId)
                .orElseThrow(() -> new SessionExerciseNotFoundException(entryId));
    }

    private static SessionExercise findEntry(Session session, UUID entryId) {
        return session.exercises().stream()
                .filter(exercise -> exercise.id().equals(entryId))
                .findFirst()
                .orElseThrow(() -> new SessionExerciseNotFoundException(session.id(), entryId));
    }
}
