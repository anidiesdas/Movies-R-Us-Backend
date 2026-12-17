package de.htw.kbe.common;

import jakarta.ws.rs.core.Response;

/**
 * Anmeldung fehlgeschlagen oder Sitzung abgelaufen (Antwort {@code 401}).
 */
public class UnauthenticatedException extends ApiException {

    /**
     * Erzeugt den Fehler.
     *
     * @param message Meldung auf Deutsch
     */
    public UnauthenticatedException(String message) {
        super(Response.Status.UNAUTHORIZED, message);
    }

    /**
     * Erzeugt den Fehler mit Ursache; die Ursache erscheint nur im Log.
     *
     * @param message Meldung auf Deutsch
     * @param cause   ursprünglicher Fehler
     */
    public UnauthenticatedException(String message, Throwable cause) {
        super(Response.Status.UNAUTHORIZED, message);
        initCause(cause);
    }
}
