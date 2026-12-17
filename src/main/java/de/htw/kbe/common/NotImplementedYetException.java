package de.htw.kbe.common;

import jakarta.ws.rs.core.Response;

/**
 * Für Endpunkte, die schon im Vertrag stehen, aber noch nicht umgesetzt sind (Antwort {@code 501}).
 */
public class NotImplementedYetException extends ApiException {

    /**
     * Erzeugt den Fehler mit einer Standardmeldung.
     */
    public NotImplementedYetException() {
        super(Response.Status.NOT_IMPLEMENTED, "Diese Funktion ist noch nicht umgesetzt.");
    }
}
