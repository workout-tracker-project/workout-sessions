package io.github.pusnejc.workouttracker.sessions.persistence;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.hibernate.exception.ConstraintViolationException;

import io.github.pusnejc.workouttracker.sessions.services.SessionDao;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.ActiveSessionExistsException;
import io.github.pusnejc.workouttracker.sessions.services.model.ExerciseSet;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionPage;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionSummary;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;

@ApplicationScoped
public class JpaSessionDao implements SessionDao {

    private final SessionEntityRepository sessionEntityRepository;

    @Inject
    public JpaSessionDao(SessionEntityRepository sessionEntityRepository) {
        this.sessionEntityRepository = sessionEntityRepository;
    }

    @Override
    public Optional<Session> findById(UUID sessionId) {
        return sessionEntityRepository.findByIdOptional(sessionId).map(this::toDomain);
    }

    @Override
    public Optional<Session> findByEntryId(UUID entryId) {
        PanacheQuery<SessionEntity> query = sessionEntityRepository.findByEntryId(entryId);
        return query.singleResultOptional().map(this::toDomain);
    }

    @Override
    public boolean existsActive() {
        return sessionEntityRepository.existsActive();
    }

    @Override
    public SessionPage findPage(SessionStatus status, LocalDate from, LocalDate to, int limit, int offset) {
        PanacheQuery<SessionEntity> query = sessionEntityRepository.findByStatusAndStartDate(status, from, to);
        int lastIndex = (int) Math.min((long) offset + limit - 1, Integer.MAX_VALUE);
        List<SessionEntity> items = query.range(offset, lastIndex).list();
        long total = query.count();
        return new SessionPage(items.stream().map(this::toSummary).toList(), limit, offset, (int) total);
    }

    @Override
    public Optional<Session> findByIdForUpdate(UUID sessionId) {
        return sessionEntityRepository.findByIdOptional(sessionId, LockModeType.PESSIMISTIC_WRITE)
                .map(this::toDomain);
    }

    @Override
    public Optional<Session> findByEntryIdForUpdate(UUID entryId) {
        // The entry can be deleted between looking up its session and locking that
        // session, so check again once the lock is held.
        return sessionEntityRepository.findSessionIdByEntryId(entryId)
                .flatMap(this::findByIdForUpdate)
                .filter(session -> session.exercises().stream()
                        .anyMatch(exercise -> exercise.id().equals(entryId)));
    }

    @Override
    public Session create(Session session) {
        SessionEntity entity = new SessionEntity(session.id(), session.startedAt());
        try {
            sessionEntityRepository.persistAndFlush(entity);
        } catch (PersistenceException e) {
            if (isViolationOf(e, "session_single_active")) {
                throw new ActiveSessionExistsException();
            }
            throw e;
        }
        return toDomain(entity);
    }

    @Override
    public Session complete(UUID sessionId, OffsetDateTime finishedAt) {
        SessionEntity entity = sessionEntityRepository.findByIdOptional(sessionId).orElseThrow();
        entity.complete(finishedAt);
        return toDomain(entity);
    }

    @Override
    public boolean delete(UUID sessionId) {
        return sessionEntityRepository.deleteById(sessionId);
    }

    @Override
    public SessionExercise addExercise(UUID sessionId, SessionExercise exercise) {
        SessionEntity sessionEntity = sessionEntityRepository.findByIdOptional(sessionId).orElseThrow();
        SessionExerciseEntity exerciseEntity = new SessionExerciseEntity(exercise.id(), exercise.catalogueExerciseId(),
                exercise.name());
        sessionEntity.addExercise(exerciseEntity);
        return toDomain(exerciseEntity);
    }

    @Override
    public boolean deleteExercise(UUID sessionId, UUID entryId) {
        SessionEntity sessionEntity = sessionEntityRepository.findByIdOptional(sessionId).orElseThrow();
        return sessionEntity.removeExercise(entryId);
    }

    @Override
    public ExerciseSet addSet(UUID entryId, ExerciseSet set) {
        ExerciseSetEntity setEntity = new ExerciseSetEntity(set.id(), set.weightKg(), set.reps());
        findExerciseEntity(entryId).addSet(setEntity);
        return toDomain(setEntity);
    }

    @Override
    public ExerciseSet updateSet(UUID entryId, ExerciseSet set) {
        ExerciseSetEntity setEntity = findExerciseEntity(entryId).getSets().stream()
                .filter(s -> s.getId().equals(set.id()))
                .findFirst()
                .orElseThrow();
        setEntity.setWeightKg(set.weightKg());
        setEntity.setReps(set.reps());
        return toDomain(setEntity);
    }

    @Override
    public boolean deleteSet(UUID entryId, UUID setId) {
        return findExerciseEntity(entryId).removeSet(setId);
    }

    private static boolean isViolationOf(Throwable e, String constraintName) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof ConstraintViolationException cve
                    && constraintName.equals(cve.getConstraintName())) {
                return true;
            }
        }
        return false;
    }

    private SessionExerciseEntity findExerciseEntity(UUID entryId) {
        SessionEntity sessionEntity = sessionEntityRepository.findByEntryId(entryId).singleResult();
        SessionExerciseEntity exerciseEntity = sessionEntity.getExercises().stream()
                .filter(exercise -> exercise.getId().equals(entryId))
                .findFirst()
                .orElseThrow(); // the service has already checked that the entry exists
        return exerciseEntity;
    }

    private Session toDomain(SessionEntity entity) {
        return new Session(
                entity.getId(),
                entity.getStartedAt(),
                entity.getFinishedAt(),
                entity.getExercises().stream()
                        .map(this::toDomain)
                        .toList());
    }

    private SessionSummary toSummary(SessionEntity entity) {
        return new SessionSummary(
                entity.getId(),
                entity.getStartedAt(),
                entity.getFinishedAt());
    }

    private SessionExercise toDomain(SessionExerciseEntity entity) {
        return new SessionExercise(
                entity.getId(),
                entity.getCatalogueExerciseId(),
                entity.getName(),
                entity.getSets().stream()
                        .map(this::toDomain)
                        .toList());
    }

    private ExerciseSet toDomain(ExerciseSetEntity entity) {
        return new ExerciseSet(
                entity.getId(),
                entity.getWeightKg(),
                entity.getReps());
    }
}
