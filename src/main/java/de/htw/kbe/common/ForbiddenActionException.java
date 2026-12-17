package de.htw.kbe.common;

import jakarta.ws.rs.core.Response;

/**
 * Die angemeldete Person darf diese Aktion nicht ausführen, z. B. nur Admins (Antwort {@code 403}).
 */
public class ForbiddenActionException extends ApiException {

    /**
     * Erzeugt den Fehler.
     *
     * @param message Meldung auf Deutsch
     */
    public ForbiddenActionException(String message) {
        super(Response.Status.FORBIDDEN, message);
    }
}
