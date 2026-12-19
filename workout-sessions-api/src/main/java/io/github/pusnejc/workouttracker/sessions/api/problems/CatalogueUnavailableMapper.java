package io.github.pusnejc.workouttracker.sessions.api.problems;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.CatalogueUnavailableException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CatalogueUnavailableMapper implements ExceptionMapper<CatalogueUnavailableException> {
      
    @Override
    public Response toResponse(CatalogueUnavailableException exception) {
        Response.Status status = Response.Status.SERVICE_UNAVAILABLE;

        Problem problem = new Problem()
            .type(Problem.TypeEnum.ABOUT_BLANK)
            .title(status.getReasonPhrase())
            .status(status.getStatusCode())
            .detail(exception.getMessage())
            .code("CATALOGUE_UNAVAILABLE");

        return Response.status(status)
            .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
            .entity(problem)
            .build();
    }
}
