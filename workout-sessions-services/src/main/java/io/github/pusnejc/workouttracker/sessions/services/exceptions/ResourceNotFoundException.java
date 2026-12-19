package io.github.pusnejc.workouttracker.sessions.services.exceptions;

public abstract class ResourceNotFoundException extends RuntimeException {

    protected ResourceNotFoundException(String message) {
        super(message);
    }
}