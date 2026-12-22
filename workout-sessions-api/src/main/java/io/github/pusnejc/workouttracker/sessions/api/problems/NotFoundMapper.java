package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.time.format.DateTimeParseException;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotFoundMapper implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException exception) {
        Throwable cause = exception.getCause();

        // Query parameters that cannot be converted (e.g. ?limit=abc) arrive as a NotFoundException
        // whose cause is the parsing error. Those are client errors in the query, so return 400.
        if (cause instanceof NumberFormatException || cause instanceof DateTimeParseException) {
            Response.Status status = Response.Status.BAD_REQUEST;

            return Response.status(status)
                .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                .entity(new Problem()
                    .type(Problem.TypeEnum.ABOUT_BLANK)
                    .title(status.getReasonPhrase())
                    .status(status.getStatusCode())
                    .detail("One or more query parameters have an invalid format.")
                    .code("INVALID_QUERY_PARAMETERS"))
                .build();
        }

        Response.Status status = Response.Status.NOT_FOUND;

        Problem problem = new Problem()
            .type(Problem.TypeEnum.ABOUT_BLANK)
            .title(status.getReasonPhrase())
            .status(status.getStatusCode())
            .detail("The requested resource does not exist.")
            .code("RESOURCE_NOT_FOUND");

        return Response.status(status)
            .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
            .entity(problem)
            .build();
    }
}
