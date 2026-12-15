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

    private final Map<UUID, Session> sessionsById = new ConcurrentHashMap<>();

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
