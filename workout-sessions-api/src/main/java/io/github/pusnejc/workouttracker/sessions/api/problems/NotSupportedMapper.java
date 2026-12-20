package io.github.pusnejc.workouttracker.sessions.api.problems;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotSupportedMapper implements ExceptionMapper<NotSupportedException> {
    @Override
    public Response toResponse(NotSupportedException exception) {
        Response.Status status = Response.Status.UNSUPPORTED_MEDIA_TYPE;

        return Response.status(status)
                .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                .entity(new Problem()
                        .type(Problem.TypeEnum.ABOUT_BLANK)
                        .title(status.getReasonPhrase())
                        .status(status.getStatusCode())
                        .detail("The request Content-Type is not supported by this endpoint.")
                        .code("UNSUPPORTED_MEDIA_TYPE"))
                .build();
    }

}
