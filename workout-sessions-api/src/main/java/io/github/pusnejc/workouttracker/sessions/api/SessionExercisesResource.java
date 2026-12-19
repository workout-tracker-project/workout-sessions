package io.github.pusnejc.workouttracker.sessions.api;

import java.net.URI;
import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.api.model.AddExerciseRequest;
import io.github.pusnejc.workouttracker.sessions.api.model.Exercise;
import io.github.pusnejc.workouttracker.sessions.services.SessionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@ApplicationScoped
public class SessionExercisesResource implements SessionExercisesApi {

    @Context
    UriInfo uriInfo;

    private final SessionService sessionService;

    @Inject
    public SessionExercisesResource(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    public Response addSessionExercise(UUID sessionId, AddExerciseRequest addExerciseRequest) {
        Exercise exercise = toDto(sessionService.addExercise(sessionId, addExerciseRequest.getCatalogueExerciseId()));
        URI location = uriInfo.getAbsolutePathBuilder().path(exercise.getId().toString()).build();
        return Response.created(location).entity(exercise).build();
    }

    @Override
    public Response deleteSessionExercise(UUID sessionId, UUID entryId) {
        sessionService.deleteExercise(sessionId, entryId);
        return Response.noContent().build();
    }
    
    private static Exercise toDto(io.github.pusnejc.workouttracker.sessions.services.model.SessionExercise sessionExercise) {
        return new Exercise()
                .id(sessionExercise.id())
                .catalogueExerciseId(sessionExercise.catalogueExerciseId())
                .name(sessionExercise.name());
    }
}
