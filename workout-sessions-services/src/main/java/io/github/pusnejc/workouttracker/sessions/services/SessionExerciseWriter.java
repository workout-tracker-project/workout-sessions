package io.github.pusnejc.workouttracker.sessions.services;

import java.util.List;
import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.services.catalogue.CatalogueExercise;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.SessionNotFoundException;
import io.github.pusnejc.workouttracker.sessions.services.model.Session;
import io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class SessionExerciseWriter {
    
    private final SessionDao sessionDao;

    @Inject
    public SessionExerciseWriter(SessionDao sessionDao) {
        this.sessionDao = sessionDao;
    }
    
    @Transactional
    public SessionExercise add(UUID sessionId, CatalogueExercise catalogueExercise) {
        Session session = sessionDao.findByIdForUpdate(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));

        SessionRules.checkCanAddExercise(session, catalogueExercise.id());
        
        return sessionDao.addExercise(sessionId, new SessionExercise(UUID.randomUUID(),
                catalogueExercise.id(), catalogueExercise.name(), List.of()));
    }
}
