package io.github.pusnejc.workouttracker.sessions.services.model;

import java.util.List;
import java.util.UUID;

public record SessionExercise(UUID id, UUID catalogueExerciseId, String name, List<ExerciseSet> sets) {
}
