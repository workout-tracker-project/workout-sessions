package io.github.pusnejc.workouttracker.sessions.api.problems;

import java.util.List;
import io.github.pusnejc.workouttracker.sessions.api.model.ProblemErrorsInner;
import io.github.pusnejc.workouttracker.sessions.services.exceptions.CatalogueExerciseNotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class CatalogueExerciseNotFoundMapper implements ExceptionMapper<CatalogueExerciseNotFoundException> {

    @Override
    public Response toResponse(CatalogueExerciseNotFoundException exception) {
        return Problems.validationFailed("One or more fields are invalid.",
                List.of(new ProblemErrorsInner()
                        .field("catalogueExerciseId")
                        .message("Exercise does not exist in Exercise Catalogue.")));
    }
}
