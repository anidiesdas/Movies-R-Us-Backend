package de.htw.kbe.user.service;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.identity.SecurityIdentityAugmentor;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import java.security.Principal;
import org.eclipse.microprofile.jwt.JsonWebToken;

/**
 * Lehnt ein noch gültiges JWT ab, wenn das Konto dazu inzwischen gelöscht ist. So antworten alle geschützten
 * Endpunkte einheitlich mit {@code 401}, statt beim Schreiben an einem fehlenden Fremdschlüssel mit {@code 500}
 * zu scheitern.
 *
 * <p>Die Prüfung läuft nur, wenn ein Endpunkt die angemeldete Person wirklich braucht; öffentliche Endpunkte
 * ({@code @PermitAll}) werten das JWT nicht aus.
 */
@ApplicationScoped
public class AccountExistsAugmentor implements SecurityIdentityAugmentor {

    private final UserService users;

    /**
     * Erstellt den Augmentor; Quarkus übergibt die Abhängigkeiten.
     *
     * @param users Konten
     */
    public AccountExistsAugmentor(UserService users) {
        this.users = users;
    }

    @Override
    public Uni<SecurityIdentity> augment(SecurityIdentity identity, AuthenticationRequestContext context) {
        Long userId = userIdOf(identity);
        if (userId == null) {
            return Uni.createFrom().item(identity);
        }
        return context.runBlocking(() -> {
            if (!users.exists(userId)) {
                throw new AuthenticationFailedException("Account of token no longer exists");
            }
            return identity;
        });
    }

    private static Long userIdOf(SecurityIdentity identity) {
        if (identity.isAnonymous()) {
            return null;
        }
        Principal principal = identity.getPrincipal();
        String subject = principal instanceof JsonWebToken token ? token.getSubject() : null;
        if (subject == null) {
            return null;
        }
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            // Kein Nutzerkonto (z. B. ein anderer Dienst); CurrentUser lehnt es selbst ab
            return null;
        }
    }
}
