package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.util.List;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
import io.github.pusnejc.workouttracker.sessions.api.model.ProblemErrorsInner;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidQueryParameterMapper implements ExceptionMapper<InvalidQueryParameterException> {

    @Override
    public Response toResponse(InvalidQueryParameterException exception) {
        Response.Status responseStatus = Response.Status.BAD_REQUEST;

        return Response.status(responseStatus)
                .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                .entity(new Problem()
                        .type(Problem.TypeEnum.ABOUT_BLANK)
                        .title(responseStatus.getReasonPhrase())
                        .status(responseStatus.getStatusCode())
                        .detail("One or more query parameters are invalid.")
                        .code("INVALID_QUERY_PARAMETERS")
                        .errors(List.of(new ProblemErrorsInner()
                                .field(exception.getField())
                                .message(exception.getMessage()))))
                .build();
    }

}
