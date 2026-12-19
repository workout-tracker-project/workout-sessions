package io.github.pusnejc.workouttracker.sessions.services.catalogue;

import java.util.UUID;

public interface CatalogueLookup {
    CatalogueExercise getExercise(UUID id);
}
