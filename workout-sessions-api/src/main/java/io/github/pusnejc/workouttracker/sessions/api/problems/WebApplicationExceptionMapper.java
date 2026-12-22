package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.util.List;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;

import io.github.pusnejc.workouttracker.sessions.api.model.ProblemErrorsInner;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException exception) {
        Throwable cause = exception.getCause();

        if (cause instanceof JsonParseException) {
            return Problems.problem(400, "Bad Request", "MALFORMED_JSON", "Malformed JSON request.");
        }

        if (cause instanceof ValueInstantiationException invalidValue) {
            return Problems.validationFailed("One or more fields are invalid.",
                    List.of(new ProblemErrorsInner()
                            .field(invalidValue.getPath().getLast().getFieldName())
                            .message("Invalid value.")));
        }

        int statusCode = exception.getResponse().getStatus();
        Response.Status known = Response.Status.fromStatusCode(statusCode);
        String code = known != null ? known.name() : "REQUEST_FAILED";

        return Problems.problem(statusCode, exception.getResponse().getStatusInfo().getReasonPhrase(), code,
                "The request could not be processed.");
    }
}
