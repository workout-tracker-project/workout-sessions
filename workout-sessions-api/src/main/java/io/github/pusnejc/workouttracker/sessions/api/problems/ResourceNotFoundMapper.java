package io.github.pusnejc.workouttracker.sessions.api.problems;

import io.github.pusnejc.workouttracker.sessions.services.exceptions.ResourceNotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ResourceNotFoundMapper implements ExceptionMapper<ResourceNotFoundException> {

    @Override
    public Response toResponse(ResourceNotFoundException exception) {
        return Problems.problem(404, "Not Found", "RESOURCE_NOT_FOUND", exception.getMessage());
    }
}
