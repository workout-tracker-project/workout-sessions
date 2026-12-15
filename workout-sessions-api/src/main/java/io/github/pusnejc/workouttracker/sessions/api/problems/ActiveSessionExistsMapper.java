package io.github.pusnejc.workouttracker.sessions.api.problems;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.ActiveSessionExistsException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ActiveSessionExistsMapper implements ExceptionMapper<ActiveSessionExistsException> {
    
    @Override
    public Response toResponse(ActiveSessionExistsException exception) {
        Response.Status status = Response.Status.CONFLICT;

        Problem problem = new Problem()
            .type(Problem.TypeEnum.ABOUT_BLANK)
            .title(status.getReasonPhrase())
            .status(status.getStatusCode())
            .detail(exception.getMessage())
            .code("ACTIVE_SESSION_EXISTS");

        return Response.status(status)
            .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
            .entity(problem)
            .build();
    }
}
