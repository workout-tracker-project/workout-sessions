package io.github.pusnejc.workouttracker.sessions.services.exceptions;

public class CatalogueUnavailableException extends RuntimeException {
    public CatalogueUnavailableException(Throwable cause) {
        super("Exercise Catalogue is unavailable.", cause);
    }

}
