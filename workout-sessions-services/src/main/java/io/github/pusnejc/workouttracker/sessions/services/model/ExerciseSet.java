package io.github.pusnejc.workouttracker.sessions.services.model;

import java.math.BigDecimal;
import java.util.UUID;

public record ExerciseSet(UUID id, BigDecimal weightKg, int reps) {
}
