package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.time.format.DateTimeParseException;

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
            return Problems.invalidQueryParameters("One or more query parameters have an invalid format.", null);
        }

        return Problems.problem(404, "Not Found", "RESOURCE_NOT_FOUND", "The requested resource does not exist.");
    }
}
