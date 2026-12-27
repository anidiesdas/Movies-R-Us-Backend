package de.htw.kbe.auth.service;

import de.htw.kbe.auth.dto.IssuedTokens;
import de.htw.kbe.auth.entity.RefreshToken;
import de.htw.kbe.auth.repository.RefreshTokenRepository;
import de.htw.kbe.common.UnauthenticatedException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.user.event.UserPasswordChangedEvent;
import io.quarkus.scheduler.Scheduled;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Set;
import org.jboss.logging.Logger;

/**
 * Stellt JWT und Refresh-Tokens aus, erneuert und widerruft sie.
 *
 * <p>Refresh-Tokens werden bei jeder Erneuerung ersetzt (Rotation). Kommt ein bereits ersetztes Token
 * nach der Kulanzzeit noch einmal, gilt es als gestohlen: Dann werden alle Sitzungen der Person beendet.
 * Kommen mehrere Anfragen mit demselben Token gleichzeitig, erneuert nur eine davon; die anderen bekommen
 * {@code 401} wie ein ersetztes Token in der Kulanzzeit.
 */
@ApplicationScoped
public class TokenService {

    /** Rolle im JWT für alle angemeldeten Personen. */
    public static final String USER_ROLE = "user";

    /** Rückgabe von {@link #revoke(String)}, wenn das Token keine gültige Sitzung war. */
    public static final long NO_SESSION = -1L;

    static final String SESSION_EXPIRED = "Deine Sitzung ist abgelaufen. Bitte melde dich neu an.";

    private static final Logger LOG = Logger.getLogger(TokenService.class);
    private static final int REFRESH_TOKEN_BYTES = 32;

    private final RefreshTokenRepository tokens;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    private final Duration accessTokenLifetime;
    private final Duration refreshTokenLifetime;
    private final Duration reuseGrace;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param tokens gespeicherte Refresh-Tokens
     * @param clock  Uhr
     * @param config Laufzeiten der Tokens
     */
    public TokenService(RefreshTokenRepository tokens, Clock clock, MoviesRusConfig config) {
        this.tokens = tokens;
        this.clock = clock;
        this.accessTokenLifetime = Duration.ofMinutes(config.auth().accessTokenMinutes());
        this.refreshTokenLifetime = Duration.ofDays(config.auth().refreshTokenDays());
        this.reuseGrace = Duration.ofSeconds(config.auth().refreshReuseGraceSeconds());
    }

    /**
     * Stellt ein neues JWT und ein neues Refresh-Token aus.
     *
     * @param userId Nutzer-ID
     * @return die Tokens
     */
    @Transactional
    public IssuedTokens issue(long userId) {
        Instant now = clock.instant();
        Instant accessExpiresAt = now.plus(accessTokenLifetime);
        String accessToken = Jwt.subject(String.valueOf(userId))
                .groups(Set.of(USER_ROLE))
                .issuedAt(now.getEpochSecond())
                .expiresAt(accessExpiresAt.getEpochSecond())
                .sign();

        String refreshToken = newRefreshToken();
        Instant refreshExpiresAt = now.plus(refreshTokenLifetime);
        RefreshToken stored = new RefreshToken(userId, hash(refreshToken), refreshExpiresAt);
        tokens.persist(stored);
        tokens.flush();
        return new IssuedTokens(userId, accessToken, accessExpiresAt, refreshToken, refreshExpiresAt);
    }

    /**
     * Tauscht ein Refresh-Token gegen neue Tokens. Das alte Token ist danach ungültig.
     *
     * @param refreshToken bisheriges Refresh-Token
     * @return neue Tokens
     * @throws UnauthenticatedException wenn das Token unbekannt, abgelaufen oder schon benutzt ist
     */
    @Transactional(dontRollbackOn = UnauthenticatedException.class)
    public IssuedTokens rotate(String refreshToken) {
        RefreshToken current = tokens.findByHash(hash(refreshToken))
                .orElseThrow(() -> new UnauthenticatedException(SESSION_EXPIRED));
        Instant now = clock.instant();
        if (current.getRevokedAt() != null) {
            handleReuse(current, now);
            throw new UnauthenticatedException(SESSION_EXPIRED);
        }
        if (!current.getExpiresAt().isAfter(now)) {
            throw new UnauthenticatedException(SESSION_EXPIRED);
        }
        if (tokens.revokeIfActive(current, now) != 1) {
            // Eine gleichzeitige Anfrage hat das Token eben erneuert: wie Wiederverwendung in der Kulanzzeit
            throw new UnauthenticatedException(SESSION_EXPIRED);
        }
        IssuedTokens next = issue(current.getUserId());
        tokens.findByHash(hash(next.refreshToken()))
                .ifPresent(replacement -> tokens.markReplaced(current.getId(), replacement.getId()));
        return next;
    }

    /**
     * Widerruft ein Refresh-Token (Abmelden auf diesem Gerät). Unbekannte, ersetzte und schon widerrufene Tokens
     * werden still ignoriert; ein abgelaufenes wird widerrufen, beendet aber keine weiteren Sitzungen.
     *
     * @param refreshToken Refresh-Token
     * @return Nutzer-ID, falls das Token bis eben gültig war, sonst {@link #NO_SESSION}
     */
    @Transactional
    public long revoke(String refreshToken) {
        Instant now = clock.instant();
        return tokens.findByHash(hash(refreshToken)).map(token -> {
            boolean wasActive = tokens.revokeIfActive(token, now) == 1;
            return wasActive && token.getExpiresAt().isAfter(now) ? token.getUserId() : NO_SESSION;
        }).orElse(NO_SESSION);
    }

    /**
     * Beendet alle Sitzungen einer Person (Abmelden auf allen Geräten).
     *
     * @param userId Nutzer-ID
     */
    @Transactional
    public void revokeAll(long userId) {
        int revoked = tokens.revokeAllForUser(userId, clock.instant());
        LOG.infof("Revoked %d refresh tokens of user %d", revoked, userId);
    }

    /**
     * Beendet alle Sitzungen, nachdem das Passwort geändert wurde.
     *
     * @param event Passwortänderung
     */
    public void onPasswordChanged(@Observes UserPasswordChangedEvent event) {
        revokeAll(event.userId());
    }

    /**
     * Löscht abgelaufene Tokens einmal am Tag.
     */
    @Scheduled(cron = "0 30 3 * * ?", timeZone = "Europe/Berlin")
    @Transactional
    public void deleteExpiredTokens() {
        long deleted = tokens.deleteExpiredBefore(clock.instant());
        LOG.infof("Deleted %d expired refresh tokens", deleted);
    }

    private void handleReuse(RefreshToken token, Instant now) {
        boolean wasRotated = token.getReplacedById() != null;
        boolean withinGrace = token.getRevokedAt().plus(reuseGrace).isAfter(now);
        if (wasRotated && !withinGrace) {
            LOG.warnf("Reuse of rotated refresh token for user %d, revoking all sessions", token.getUserId());
            tokens.revokeAllForUser(token.getUserId(), now);
        }
    }

    private String newRefreshToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * SHA-256 eines Tokens als Hex-Text; nur dieser Wert wird gespeichert.
     *
     * @param token Token im Klartext
     * @return Hash als Hex-Text
     */
    static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
