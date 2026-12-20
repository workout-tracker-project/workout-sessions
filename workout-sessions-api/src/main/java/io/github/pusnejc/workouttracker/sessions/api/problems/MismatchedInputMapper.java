package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.util.List;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import io.github.pusnejc.workouttracker.sessions.api.model.Problem;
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
            String propertyName = upe.getPropertyName();

            return unprocessable("One or more fields are invalid.", List.of(new ProblemErrorsInner().field(propertyName)
                    .message("Unknown field.")));
        }

        // wrong value type in JSON body
        if (!exception.getPath().isEmpty()) {
            String field = exception.getPath().getLast().getFieldName();

            return unprocessable("One or more fields are invalid.", List.of(new ProblemErrorsInner().field(field)
                    .message("Invalid value.")));
        }

        // wrong JSON structure (e.g. array instead of object)
        return unprocessable("Request body must be a JSON object.", null);
    }

    private static Response unprocessable(String detail, List<ProblemErrorsInner> errors) {
        return Response.status(422)
                .type(ProblemMediaType.APPLICATION_PROBLEM_JSON)
                .entity(new Problem().type(Problem.TypeEnum.ABOUT_BLANK)
                        .title("Unprocessable Content")
                        .status(422)
                        .detail(detail)
                        .code("VALIDATION_FAILED")
                        .errors(errors))
                .build();
    }
}
