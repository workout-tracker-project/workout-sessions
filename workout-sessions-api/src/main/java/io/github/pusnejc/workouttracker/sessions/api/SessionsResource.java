package io.github.pusnejc.workouttracker.sessions.api;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.api.model.CompleteSessionRequest;
import io.github.pusnejc.workouttracker.sessions.api.model.ExerciseDetails;
import io.github.pusnejc.workouttracker.sessions.api.model.Session;
import io.github.pusnejc.workouttracker.sessions.api.model.SessionDetails;
import io.github.pusnejc.workouttracker.sessions.api.model.SessionPage;
import io.github.pusnejc.workouttracker.sessions.api.model.SessionStatus;
import io.github.pusnejc.workouttracker.sessions.api.model.WorkoutSet;
import io.github.pusnejc.workouttracker.sessions.api.problems.InvalidQueryParameterException;
import io.github.pusnejc.workouttracker.sessions.services.SessionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@ApplicationScoped
public class SessionsResource implements SessionsApi {

    @Context
    UriInfo uriInfo;

    private final SessionService sessionService;

    @Inject
    public SessionsResource(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    public Response completeSession(UUID sessionId, CompleteSessionRequest completeSessionRequest) {
        Session session = toDto(sessionService.completeSession(sessionId).summary());
        return Response.ok(session).build();
    }

    @Override
    public Response createSession() {
        Session session = toDto(sessionService.startSession().summary());
        URI location = uriInfo.getAbsolutePathBuilder().path(session.getId().toString()).build();
        return Response.created(location).entity(session).build();
    }

    @Override
    public Response deleteSession(UUID sessionId) {
        sessionService.deleteSession(sessionId);
        return Response.noContent().build();
    }

    @Override
    public Response getSession(UUID sessionId) {
        return Response.ok(toDetailsDto(sessionService.getSession(sessionId))).build();
    }

    @Override
    public Response getSessions(String status, Integer limit, Integer offset, LocalDate from,
            LocalDate to) {

        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidQueryParameterException("to", "must be on or after from");
        }

        return Response.ok(toDto(sessionService.listSessions(toDomainStatus(status), from, to, limit, offset))).build();
    }

    private static io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus toDomainStatus(
            String status) {
        return switch (status) {
            case "ACTIVE" -> io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus.ACTIVE;
            case "COMPLETED" -> io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus.COMPLETED;
            default -> throw new InvalidQueryParameterException("status", "must be one of: ACTIVE, COMPLETED");
        };
    }

    private static SessionStatus toDto(io.github.pusnejc.workouttracker.sessions.services.model.SessionStatus status) {
        return switch (status) {
            case ACTIVE -> SessionStatus.ACTIVE;
            case COMPLETED -> SessionStatus.COMPLETED;
        };
    }

    private static SessionPage toDto(io.github.pusnejc.workouttracker.sessions.services.model.SessionPage sessionPage) {
        return new SessionPage()
                .items(sessionPage.sessions().stream()
                        .map(SessionsResource::toDto)
                        .toList())
                .limit(sessionPage.limit())
                .offset(sessionPage.offset())
                .total(sessionPage.total());
    }

    private static Session toDto(io.github.pusnejc.workouttracker.sessions.services.model.SessionSummary session) {
        return new Session()
                .id(session.id())
                .startedAt(session.startedAt())
                .finishedAt(session.finishedAt())
                .status(toDto(session.status()));
    }

    private static SessionDetails toDetailsDto(
            io.github.pusnejc.workouttracker.sessions.services.model.Session session) {
        return new SessionDetails()
                .id(session.id())
                .startedAt(session.startedAt())
                .finishedAt(session.finishedAt())
                .status(toDto(session.status()))
                .exercises(session.exercises().stream()
                        .map(exercise -> new ExerciseDetails()
                                .id(exercise.id())
                                .catalogueExerciseId(exercise.catalogueExerciseId())
                                .name(exercise.name())
                                .sets(exercise.sets().stream()
                                        .map(set -> new WorkoutSet()
                                                .id(set.id())
                                                .weightKg(set.weightKg())
                                                .reps(set.reps()))
                                        .toList()))
                        .toList());
    }
}
