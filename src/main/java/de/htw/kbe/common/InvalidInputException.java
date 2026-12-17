package de.htw.kbe.common;

import jakarta.ws.rs.core.Response;

/**
 * Eine fachlich ungültige Eingabe, die Bean Validation nicht erkennt (Antwort {@code 400}).
 */
public class InvalidInputException extends ApiException {

    /**
     * Erzeugt den Fehler.
     *
     * @param message Meldung auf Deutsch
     */
    public InvalidInputException(String message) {
        super(Response.Status.BAD_REQUEST, message);
    }
}
