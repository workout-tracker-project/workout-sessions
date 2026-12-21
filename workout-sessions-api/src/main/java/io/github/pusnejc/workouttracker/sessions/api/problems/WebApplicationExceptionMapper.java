package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.util.List;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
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
            Response.Status status = Response.Status.BAD_REQUEST;

            return Response.status(status)
                    .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                    .entity(new Problem()
                            .type(Problem.TypeEnum.ABOUT_BLANK)
                            .title(status.getReasonPhrase())
                            .status(status.getStatusCode())
                            .detail("Malformed JSON request.")
                            .code("MALFORMED_JSON"))
                    .build();
        }

        if (cause instanceof ValueInstantiationException invalidValue) {
            String field = invalidValue.getPath().getLast().getFieldName();

            return Response.status(422)
                    .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                    .entity(new Problem()
                            .type(Problem.TypeEnum.ABOUT_BLANK)
                            .title("Unprocessable Content")
                            .status(422)
                            .detail("One or more fields are invalid.")
                            .code("VALIDATION_FAILED")
                            .errors(List.of(new ProblemErrorsInner()
                                    .field(field)
                                    .message("Invalid value."))))
                    .build();
        }

        int statusCode = exception.getResponse().getStatus();
        Response.Status known = Response.Status.fromStatusCode(statusCode);
        String code = known != null ? known.name() : "REQUEST_FAILED";

        return Response.status(statusCode)
                .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                .entity(new Problem()
                        .type(Problem.TypeEnum.ABOUT_BLANK)
                        .title(exception.getResponse().getStatusInfo().getReasonPhrase())
                        .status(statusCode)
                        .detail("The request could not be processed.")
                        .code(code))
                .build();
    }

}
