package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.util.List;

import io.github.pusnejc.workouttracker.sessions.api.model.ProblemErrorsInner;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InvalidQueryParameterMapper implements ExceptionMapper<InvalidQueryParameterException> {

    @Override
    public Response toResponse(InvalidQueryParameterException exception) {
        return Problems.invalidQueryParameters("One or more query parameters are invalid.",
                List.of(new ProblemErrorsInner()
                        .field(exception.getField())
                        .message(exception.getMessage())));
    }
}
