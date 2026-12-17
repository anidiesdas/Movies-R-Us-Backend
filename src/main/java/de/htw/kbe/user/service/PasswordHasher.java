package de.htw.kbe.user.service;

import de.htw.kbe.common.config.MoviesRusConfig;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Erzeugt und prüft BCrypt-Hashes von Passwörtern.
 */
@ApplicationScoped
public class PasswordHasher {

    private final int cost;
    private final String dummyHash;

    /**
     * Erstellt den Hasher; Quarkus übergibt den Kostenfaktor aus der Konfiguration.
     *
     * @param config Einstellungen mit {@code moviesrus.auth.bcrypt-cost}
     */
    public PasswordHasher(MoviesRusConfig config) {
        this.cost = config.auth().bcryptCost();
        this.dummyHash = hash("timing-protection-only");
    }

    /**
     * Berechnet den BCrypt-Hash eines Passworts mit zufälligem Salt.
     *
     * @param password Passwort im Klartext
     * @return Hash im Modular-Crypt-Format ({@code $2a$12$…})
     */
    public String hash(String password) {
        return BcryptUtil.bcryptHash(password, cost);
    }

    /**
     * Prüft ein Passwort gegen einen gespeicherten Hash.
     *
     * @param password Passwort im Klartext
     * @param hash     gespeicherter Hash
     * @return {@code true}, wenn das Passwort passt
     */
    public boolean matches(String password, String hash) {
        return BcryptUtil.matches(password, hash);
    }

    /**
     * Rechnet einen Vergleich gegen einen festen Hash, damit ein Login mit unbekannter E-Mail-Adresse
     * genauso lange dauert wie einer mit falschem Passwort.
     *
     * @param password eingegebenes Passwort
     */
    public void simulateCheck(String password) {
        matches(password, dummyHash);
    }
}
