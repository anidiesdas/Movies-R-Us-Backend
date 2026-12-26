package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.Badge;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.List;

/**
 * Erreichte Meilensteine, darunter die Abzeichen.
 */
@ApplicationScoped
public class BadgeRepository implements PanacheRepository<Badge> {

    /**
     * Alle Abzeichen einer Person.
     *
     * @param userId Person
     * @return Abzeichen
     */
    public List<Badge> findByUser(long userId) {
        return list("userId", userId);
    }

    /**
     * Speichert ein Abzeichen, wenn die Person es noch nicht hat. Gleichzeitige Anfragen erzeugen keinen
     * Fehler, weil die Datenbank doppelte Zeilen still verwirft.
     *
     * @param userId   Person
     * @param key      Schlüssel des Meilensteins
     * @param earnedAt Zeitpunkt
     * @return {@code true}, wenn es neu ist
     */
    public boolean insertIfMissing(long userId, String key, Instant earnedAt) {
        int inserted = getEntityManager().createNativeQuery("""
                insert into badges (user_id, badge_key, earned_at, created_at)
                values (:userId, :key, :earnedAt, :earnedAt)
                on conflict (user_id, badge_key) do nothing""")
                .setParameter("userId", userId)
                .setParameter("key", key)
                .setParameter("earnedAt", earnedAt)
                .executeUpdate();
        return inserted > 0;
    }

    /**
     * Pinnt Abzeichen in der angegebenen Reihenfolge an und löst alle anderen. Das erste Update sperrt alle
     * Abzeichen der Person, damit gleichzeitige Anfragen nacheinander laufen und kein Platz doppelt vergeben wird.
     *
     * @param userId Person
     * @param keys   Schlüssel erreichter Abzeichen, das erste kommt auf Platz 1
     */
    public void replacePins(long userId, List<String> keys) {
        update("pinPosition = null where userId = ?1", userId);
        int position = 1;
        for (String key : keys) {
            update("pinPosition = ?1 where userId = ?2 and key = ?3", position, userId, key);
            position++;
        }
    }

    /**
     * Wie viele Personen einen Meilenstein erreicht haben.
     *
     * @param key Schlüssel des Meilensteins
     * @return Anzahl
     */
    public long countByKey(String key) {
        return count("key", key);
    }
}
