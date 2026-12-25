package de.htw.kbe.auth.service;

import de.htw.kbe.auth.dto.AdminTokenResponse;
import de.htw.kbe.auth.dto.AuthLoginRequest;
import de.htw.kbe.common.UnauthenticatedException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.common.security.Roles;
import de.htw.kbe.user.service.PasswordHasher;
import de.htw.kbe.user.service.UserService;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.jboss.logging.Logger;

/**
 * Anmeldung zur Verwaltung von Meilensteinen und Cosmetics.
 *
 * <p>Der Zugang ist kein Konto in der Datenbank: E-Mail und BCrypt-Hash des Passworts kommen aus den
 * Umgebungsvariablen {@code ADMIN_EMAIL} und {@code ADMIN_PASSWORD_HASH}. Fehlt eines davon, ist die
 * Anmeldung abgeschaltet. Wie beim normalen Login ist die Meldung immer „E-Mail oder Passwort falsch.“, und
 * nach 5 Fehlversuchen ist der Zugang 15 Minuten gesperrt (nur im Speicher; ein Neustart hebt die Sperre auf).
 */
@ApplicationScoped
public class AdminAuthService {

    private static final Logger LOG = Logger.getLogger(AdminAuthService.class);
    private static final String SUBJECT = "admin";
    private static final String BCRYPT_A = "$2a$";
    private static final Set<String> BCRYPT_ALIASES = Set.of("$2b$", "$2y$");

    private final PasswordHasher hasher;
    private final Clock clock;
    private final Optional<String> email;
    private final Optional<String> passwordHash;
    private final Duration accessTokenLifetime;
    private final int maxFailedLogins;
    private final Duration lockDuration;
    private int failedLogins;
    private Instant lockedUntil = Instant.MIN;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param hasher Prüfung von BCrypt-Hashes
     * @param clock  Uhr
     * @param config Einstellungen
     */
    public AdminAuthService(PasswordHasher hasher, Clock clock, MoviesRusConfig config) {
        this.hasher = hasher;
        this.clock = clock;
        this.email = config.admin().email().map(String::strip).filter(value -> !value.isEmpty())
                .map(value -> value.toLowerCase(Locale.ROOT));
        this.passwordHash = config.admin().passwordHash().map(String::strip).filter(value -> !value.isEmpty())
                .map(AdminAuthService::normalizeHash);
        this.accessTokenLifetime = Duration.ofMinutes(config.auth().accessTokenMinutes());
        this.maxFailedLogins = config.auth().maxFailedLogins();
        this.lockDuration = Duration.ofMinutes(config.auth().lockMinutes());
    }

    /**
     * Meldet zur Verwaltung an.
     *
     * @param request E-Mail und Passwort
     * @return JWT mit der Rolle {@code admin}
     * @throws UnauthenticatedException immer mit derselben Meldung, egal warum
     */
    public synchronized AdminTokenResponse login(AuthLoginRequest request) {
        Instant now = clock.instant();
        if (email.isEmpty() || passwordHash.isEmpty()) {
            hasher.simulateCheck(request.password());
            LOG.warn("Admin login attempted, but admin access is not configured");
            throw new UnauthenticatedException(UserService.LOGIN_FAILED);
        }
        boolean emailMatches = email.get().equals(request.email().strip().toLowerCase(Locale.ROOT));
        boolean passwordMatches = matches(request.password(), passwordHash.get());
        if (now.isBefore(lockedUntil) || !emailMatches || !passwordMatches) {
            registerFailure(now);
            throw new UnauthenticatedException(UserService.LOGIN_FAILED);
        }
        failedLogins = 0;
        Instant expiresAt = now.plus(accessTokenLifetime);
        String token = Jwt.subject(SUBJECT)
                .groups(Set.of(Roles.ADMIN))
                .issuedAt(now.getEpochSecond())
                .expiresAt(expiresAt.getEpochSecond())
                .sign();
        LOG.info("Admin logged in");
        return new AdminTokenResponse(token, expiresAt);
    }

    private boolean matches(String password, String hash) {
        try {
            return hasher.matches(password, hash);
        } catch (RuntimeException e) {
            LOG.error("ADMIN_PASSWORD_HASH is not a valid BCrypt hash");
            return false;
        }
    }

    private void registerFailure(Instant now) {
        if (now.isBefore(lockedUntil)) {
            return;
        }
        failedLogins++;
        if (failedLogins >= maxFailedLogins) {
            failedLogins = 0;
            lockedUntil = now.plus(lockDuration);
            LOG.warnf("Admin login locked until %s after too many failed attempts", lockedUntil);
        }
    }

    /**
     * BCrypt-Varianten {@code $2b$} und {@code $2y$} (z. B. von {@code htpasswd}) rechnen wie {@code $2a$};
     * die Prüfung in Quarkus kennt nur {@code $2a$}.
     *
     * @param hash Hash aus der Konfiguration
     * @return Hash mit {@code $2a$}
     */
    static String normalizeHash(String hash) {
        if (hash.length() > BCRYPT_A.length() && BCRYPT_ALIASES.contains(hash.substring(0, BCRYPT_A.length()))) {
            return BCRYPT_A + hash.substring(BCRYPT_A.length());
        }
        return hash;
    }
}
