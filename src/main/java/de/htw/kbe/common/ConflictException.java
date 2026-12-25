package de.htw.kbe.common;

import jakarta.ws.rs.core.Response;

/**
 * Die Anfrage widerspricht vorhandenen Daten, z. B. doppelte E-Mail-Adresse (Antwort {@code 409}).
 */
public class ConflictException extends ApiException {

    /**
     * Erzeugt den Fehler.
     *
     * @param message Meldung auf Deutsch
     */
    public ConflictException(String message) {
        super(Response.Status.CONFLICT, message);
    }

    /**
     * Erzeugt den Fehler mit Ursache.
     *
     * @param message Meldung auf Deutsch
     * @param cause   ursprünglicher Fehler, nur für das Log
     */
    public ConflictException(String message, Throwable cause) {
        super(Response.Status.CONFLICT, message);
        initCause(cause);
    }
}
