package io.github.pusnejc.workouttracker.sessions.services.catalogue;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CatalogueExercise(UUID id, String name) {
}
