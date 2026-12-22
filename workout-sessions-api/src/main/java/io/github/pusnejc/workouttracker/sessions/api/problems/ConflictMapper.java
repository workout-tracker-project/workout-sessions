package io.github.pusnejc.workouttracker.sessions.api.problems;

import io.github.pusnejc.workouttracker.sessions.services.exceptions.ConflictException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ConflictMapper implements ExceptionMapper<ConflictException> {

    @Override
    public Response toResponse(ConflictException exception) {
        return Problems.problem(409, "Conflict", exception.getCode(), exception.getMessage());
    }
}
