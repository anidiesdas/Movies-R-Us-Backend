package de.htw.kbe.common.security;

import de.htw.kbe.common.UnauthenticatedException;
import jakarta.enterprise.context.RequestScoped;
import org.eclipse.microprofile.jwt.JsonWebToken;

/**
 * Die angemeldete Person der aktuellen Anfrage, gelesen aus dem JWT ({@code sub} = Nutzer-ID).
 */
@RequestScoped
public class CurrentUser {

    private static final String LOGIN_REQUIRED = "Bitte melde dich an.";

    private final JsonWebToken token;

    /**
     * Erstellt die Bean; Quarkus übergibt das JWT der Anfrage.
     *
     * @param token JWT der Anfrage
     */
    public CurrentUser(JsonWebToken token) {
        this.token = token;
    }

    /**
     * Liefert die ID der angemeldeten Person.
     *
     * @return Nutzer-ID
     * @throws UnauthenticatedException wenn kein gültiges Token vorliegt
     */
    public long id() {
        String subject = token == null ? null : token.getSubject();
        if (subject == null) {
            throw new UnauthenticatedException(LOGIN_REQUIRED);
        }
        try {
            return Long.parseLong(subject);
        } catch (NumberFormatException e) {
            throw new UnauthenticatedException(LOGIN_REQUIRED, e);
        }
    }
}
