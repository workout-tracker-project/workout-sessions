package io.github.pusnejc.workouttracker.sessions.api;

import java.net.URI;
import java.util.UUID;

import io.github.pusnejc.workouttracker.sessions.api.model.CreateSetRequest;
import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
import io.github.pusnejc.workouttracker.sessions.api.model.UpdateSetRequest;
import io.github.pusnejc.workouttracker.sessions.api.model.WorkoutSet;
import io.github.pusnejc.workouttracker.sessions.api.problems.ProblemMediaType;
import io.github.pusnejc.workouttracker.sessions.services.SessionService;
import io.github.pusnejc.workouttracker.sessions.services.model.ExerciseSet;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@ApplicationScoped
public class SetsResource implements SetsApi {

    @Context
    UriInfo uriInfo;

    private final SessionService sessionService;

    @Inject
    public SetsResource(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    public Response createSet(UUID entryId, CreateSetRequest createSetRequest) {
        WorkoutSet set = toDto(
                sessionService.addSet(entryId, createSetRequest.getWeightKg(), createSetRequest.getReps()));
        URI location = uriInfo.getAbsolutePathBuilder().path(set.getId().toString()).build();
        return Response.created(location).entity(set).build();
    }

    @Override
    public Response deleteSet(UUID entryId, UUID setId) {
        sessionService.deleteSet(entryId, setId);
        return Response.noContent().build();
    }

    @Override
    public Response updateSet(UUID entryId, UUID setId, UpdateSetRequest updateSetRequest) {
        if (updateSetRequest.getWeightKg() == null && updateSetRequest.getReps() == null) {
            return Response.status(422)
                    .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                    .entity(new Problem()
                            .type(Problem.TypeEnum.ABOUT_BLANK)
                            .title("Unprocessable Content")
                            .status(422)
                            .detail("At least one field must be supplied.")
                            .code("VALIDATION_FAILED"))
                    .build();
        }

        return Response.ok(toDto(
                sessionService.editSet(entryId, setId, updateSetRequest.getWeightKg(), updateSetRequest.getReps())))
                .build();
    }

    private static WorkoutSet toDto(ExerciseSet set) {
        return new WorkoutSet()
                .id(set.id())
                .weightKg(set.weightKg())
                .reps(set.reps());
    }
}
