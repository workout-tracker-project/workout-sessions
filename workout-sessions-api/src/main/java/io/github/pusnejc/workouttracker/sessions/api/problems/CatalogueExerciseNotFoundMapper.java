package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.util.List;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
import io.github.pusnejc.workouttracker.sessions.api.model.ProblemErrorsInner;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.CatalogueExerciseNotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CatalogueExerciseNotFoundMapper implements ExceptionMapper<CatalogueExerciseNotFoundException> {

    @Override
    public Response toResponse(CatalogueExerciseNotFoundException exception) {

        Problem problem = new Problem()
                .type(Problem.TypeEnum.ABOUT_BLANK)
                .title("Unprocessable Content")
                .status(422)
                .detail("One or more fields are invalid.")
                .code("VALIDATION_FAILED")
                .errors(List.of(new ProblemErrorsInner()
                        .field("catalogueExerciseId")
                        .message("Exercise does not exist in Exercise Catalogue.")));

        return Response.status(422)
                .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                .entity(problem)
                .build();
    }
}
