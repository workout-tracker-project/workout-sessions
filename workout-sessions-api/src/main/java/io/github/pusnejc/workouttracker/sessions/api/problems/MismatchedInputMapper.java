package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.util.List;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import io.github.pusnejc.workouttracker.sessions.api.model.ProblemErrorsInner;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class MismatchedInputMapper implements ExceptionMapper<MismatchedInputException> {

    @Override
    public Response toResponse(MismatchedInputException exception) {

        // unknown field in JSON body
        if (exception instanceof UnrecognizedPropertyException upe) {
            return Problems.validationFailed("One or more fields are invalid.",
                    List.of(new ProblemErrorsInner()
                            .field(upe.getPropertyName())
                            .message("Unknown field.")));
        }

        // wrong value type in JSON body
        if (!exception.getPath().isEmpty()) {
            return Problems.validationFailed("One or more fields are invalid.",
                    List.of(new ProblemErrorsInner()
                            .field(exception.getPath().getLast().getFieldName())
                            .message("Invalid value.")));
        }

        // wrong JSON structure (e.g. array instead of object)
        return Problems.validationFailed("Request body must be a JSON object.", null);
    }
}
