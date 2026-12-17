package de.htw.kbe.common;

import jakarta.ws.rs.core.Response;

/**
 * Basisklasse für fachliche Fehler, die als {@link ErrorResponse} an den Client gehen.
 */
public class ApiException extends RuntimeException {

    private final Response.Status status;

    /**
     * Erzeugt einen fachlichen Fehler.
     *
     * @param status  HTTP-Status der Antwort
     * @param message Meldung auf Deutsch, wird dem Nutzer angezeigt
     */
    public ApiException(Response.Status status, String message) {
        super(message);
        this.status = status;
    }

    public Response.Status getStatus() {
        return status;
    }
}
