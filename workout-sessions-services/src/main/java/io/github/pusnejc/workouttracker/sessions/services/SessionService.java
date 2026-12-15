package io.github.pusnejc.workouttracker.sessions.services;

import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.services.model.Session;

public interface SessionService {
    Session startSession();
    Session getSession(UUID id);
    void deleteSession(UUID id);
}
