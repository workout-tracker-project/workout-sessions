package io.github.pusnejc.workouttracker.sessions.api.problems;

import io.github.pusnejc.workouttracker.sessions.services.exceptions.CatalogueUnavailableException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CatalogueUnavailableMapper implements ExceptionMapper<CatalogueUnavailableException> {

    @Override
    public Response toResponse(CatalogueUnavailableException exception) {
        return Problems.problem(503, "Service Unavailable", "CATALOGUE_UNAVAILABLE", exception.getMessage());
    }
}
