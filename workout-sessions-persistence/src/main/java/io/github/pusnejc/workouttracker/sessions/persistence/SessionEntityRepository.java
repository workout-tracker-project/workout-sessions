package io.github.pusnejc.workouttracker.sessions.persistence;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SessionEntityRepository implements PanacheRepositoryBase<SessionEntity, UUID> {
    public PanacheQuery<SessionEntity> findByEntryId(UUID entryId) {
        return find("select s from SessionEntity s join s.exercises e where e.id = ?1", entryId);
    }

    public boolean existsActive() {
        return count("finishedAt is null") > 0;
    }

    public PanacheQuery<SessionEntity> findByStatusAndStartDate(SessionStatus status, LocalDate from, LocalDate to) {
        StringBuilder query = new StringBuilder(
                status == SessionStatus.ACTIVE ? "finishedAt is null" : "finishedAt is not null");
        Map<String, Object> params = new HashMap<>();

        if (from != null) {
            query.append(" and startedAt >= :from");
            params.put("from", from.atStartOfDay().atOffset(ZoneOffset.UTC));
        }
        if (to != null) {
            query.append(" and startedAt < :to");
            params.put("to", to.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC));
        }

        return find(query.toString(), Sort.descending("startedAt").and("id"), params);
    }

    // Selects only the ID: loading the session here would put it in the persistence context
    // before it is locked, and the lock would not refresh its state.
    public Optional<UUID> findSessionIdByEntryId(UUID entryId) {
        return getEntityManager()
                .createQuery("select e.session.id from SessionExerciseEntity e where e.id = :id", UUID.class)
                .setParameter("id", entryId)
                .getResultStream().findFirst();
    }
}
