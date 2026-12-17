package de.htw.kbe.common;

import jakarta.ws.rs.core.Response;

/**
 * Ein externer Dienst wie TMDB ist nicht erreichbar oder antwortet fehlerhaft (Antwort {@code 503}).
 */
public class ExternalServiceException extends ApiException {

    /**
     * Erzeugt den Fehler.
     *
     * @param message Meldung auf Deutsch
     * @param cause   ursprünglicher Fehler, nur für das Log
     */
    public ExternalServiceException(String message, Throwable cause) {
        super(Response.Status.SERVICE_UNAVAILABLE, message);
        initCause(cause);
    }
}
