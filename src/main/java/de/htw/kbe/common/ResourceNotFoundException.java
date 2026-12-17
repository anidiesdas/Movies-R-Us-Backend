package de.htw.kbe.common;

import jakarta.ws.rs.core.Response;

/**
 * Etwas existiert nicht oder gehört einer anderen Person (Antwort {@code 404}).
 */
public class ResourceNotFoundException extends ApiException {

    /**
     * Erzeugt den Fehler.
     *
     * @param message Meldung auf Deutsch
     */
    public ResourceNotFoundException(String message) {
        super(Response.Status.NOT_FOUND, message);
    }

    /**
     * Erzeugt den Fehler mit Ursache; die Ursache erscheint nur im Log.
     *
     * @param message Meldung auf Deutsch
     * @param cause   ursprünglicher Fehler
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(Response.Status.NOT_FOUND, message);
        initCause(cause);
    }
}
