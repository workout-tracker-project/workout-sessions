package io.github.pusnejc.workouttracker.sessions.api.problems;

import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotSupportedMapper implements ExceptionMapper<NotSupportedException> {

    @Override
    public Response toResponse(NotSupportedException exception) {
        return Problems.problem(415, "Unsupported Media Type", "UNSUPPORTED_MEDIA_TYPE",
                "The request Content-Type is not supported by this endpoint.");
    }
}
