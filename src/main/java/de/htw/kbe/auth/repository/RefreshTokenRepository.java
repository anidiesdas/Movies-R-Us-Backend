package de.htw.kbe.auth.repository;

import de.htw.kbe.auth.entity.RefreshToken;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.Optional;

/**
 * Zugriff auf die Refresh-Tokens.
 */
@ApplicationScoped
public class RefreshTokenRepository implements PanacheRepository<RefreshToken> {

    /**
     * Sucht ein Token über seinen Hash.
     *
     * @param tokenHash SHA-256-Hash
     * @return das Token, falls vorhanden
     */
    public Optional<RefreshToken> findByHash(String tokenHash) {
        return find("tokenHash", tokenHash).firstResultOptional();
    }

    /**
     * Widerruft alle noch gültigen Tokens einer Person.
     *
     * @param userId Nutzer-ID
     * @param now    Zeitpunkt des Widerrufs
     * @return Anzahl widerrufener Tokens
     */
    public int revokeAllForUser(long userId, Instant now) {
        return update("revokedAt = ?1 where userId = ?2 and revokedAt is null", now, userId);
    }

    /**
     * Löscht Tokens, die vor dem Stichtag abgelaufen sind.
     *
     * @param before Stichtag
     * @return Anzahl gelöschter Tokens
     */
    public long deleteExpiredBefore(Instant before) {
        return delete("expiresAt < ?1", before);
    }
}
