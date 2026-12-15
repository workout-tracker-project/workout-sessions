package io.github.pusnejc.workouttracker.sessions.services.exceptions;

public class ActiveSessionExistsException extends RuntimeException {
    public ActiveSessionExistsException() {
        super("A workout session is already active.");
    }
}
