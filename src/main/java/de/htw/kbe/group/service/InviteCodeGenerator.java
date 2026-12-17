package de.htw.kbe.group.service;

import de.htw.kbe.common.config.MoviesRusConfig;
import jakarta.enterprise.context.ApplicationScoped;
import java.security.SecureRandom;
import java.util.function.Predicate;

/**
 * Erzeugt Einladungscodes ohne leicht verwechselbare Zeichen (kein {@code I}, {@code O}, {@code 0},
 * {@code 1}), damit man sie gut vorlesen und abtippen kann.
 */
@ApplicationScoped
public class InviteCodeGenerator {

    static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final int MAX_ATTEMPTS = 20;

    private final SecureRandom random = new SecureRandom();
    private final int length;

    /**
     * Erstellt den Generator; Quarkus übergibt die Länge aus der Konfiguration.
     *
     * @param config Einstellungen mit {@code moviesrus.group.invite-code-length}
     */
    public InviteCodeGenerator(MoviesRusConfig config) {
        this.length = config.group().inviteCodeLength();
    }

    /**
     * Erzeugt einen Code, der die Bedingung erfüllt, z. B. „noch nicht vergeben“.
     *
     * @param isAvailable prüft, ob ein Code frei ist
     * @return freier Code
     * @throws IllegalStateException wenn nach vielen Versuchen kein freier Code gefunden wurde
     */
    public String generate(Predicate<String> isAvailable) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            String candidate = randomCode();
            if (isAvailable.test(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("No free invite code after " + MAX_ATTEMPTS + " attempts");
    }

    private String randomCode() {
        StringBuilder code = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}
