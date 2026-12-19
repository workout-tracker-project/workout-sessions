package io.github.pusnejc.workouttracker.sessions.services.exceptions;

public class ActiveSessionExistsException extends ConflictException {
    public ActiveSessionExistsException() {
        super("ACTIVE_SESSION_EXISTS", "A workout session is already active.");
    }
}
