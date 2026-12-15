package io.github.pusnejc.workouttracker.sessions.services;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import io.github.pusnejc.workouttracker.sessions.services.exceptions.ActiveSessionExistsException;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class InMemorySessionService implements SessionService {

    private final Map<UUID, Session> sessionsById = new ConcurrentHashMap<>(Map.of(
            uuid("0b6a1c2e-3f4d-4a5b-8c6d-7e8f9a0b1c2d"), session(
                    "0b6a1c2e-3f4d-4a5b-8c6d-7e8f9a0b1c2d",
                    "2026-12-01T17:00:00Z", "2026-12-01T18:10:00Z"),
            uuid("5c7d8e9f-0a1b-4c2d-9e3f-4a5b6c7d8e9f"), session(
                    "5c7d8e9f-0a1b-4c2d-9e3f-4a5b6c7d8e9f",
                    "2026-12-08T16:30:00Z", "2026-12-08T17:45:00Z")));

    private static UUID uuid(String id) {
        return UUID.fromString(id);
    }

    private static Session session(String id, String startedAt, String finishedAt) {
        return new Session(uuid(id), OffsetDateTime.parse(startedAt), OffsetDateTime.parse(finishedAt));
    }

    @Override
    public synchronized Session startSession() {
        boolean hasActive = sessionsById.values().stream()
                .anyMatch(session -> session.status() == SessionStatus.ACTIVE);
        if (hasActive) {
            throw new ActiveSessionExistsException();
        }
        Session session = new Session(UUID.randomUUID(), OffsetDateTime.now(ZoneOffset.UTC), null);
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

}
