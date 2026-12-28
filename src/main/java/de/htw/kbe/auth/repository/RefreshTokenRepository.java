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
     * Widerruft ein Token nur, wenn es noch nicht widerrufen ist. Die Datenbank sperrt dabei die Zeile; von
     * mehreren gleichzeitigen Aufrufen für dasselbe Token ändert deshalb genau einer die Zeile.
     *
     * @param token gespeichertes Token
     * @param now   Zeitpunkt des Widerrufs
     * @return {@code 1}, wenn dieser Aufruf das Token widerrufen hat, sonst {@code 0}
     */
    public int revokeIfActive(RefreshToken token, Instant now) {
        return update("revokedAt = ?1 where id = ?2 and revokedAt is null", now, token.getId());
    }

    /**
     * Merkt sich, welches Token ein erneuertes Token ersetzt hat.
     *
     * @param id           ID des alten Tokens
     * @param replacedById ID des neuen Tokens
     */
    public void markReplaced(long id, long replacedById) {
        update("replacedById = ?1 where id = ?2", replacedById, id);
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
