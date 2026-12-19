package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.XpEvent;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.Collection;

/**
 * Zugriff auf die Gutschriften von Erfahrungspunkten.
 */
@ApplicationScoped
public class XpEventRepository implements PanacheRepository<XpEvent> {

    /**
     * Prüft, ob es eine Gutschrift für diese Quelle schon gibt.
     *
     * @param userId    Person
     * @param source    Quelle
     * @param sourceRef Referenz
     * @return {@code true}, wenn schon gutgeschrieben
     */
    public boolean exists(long userId, XpSource source, String sourceRef) {
        return count("userId = ?1 and source = ?2 and sourceRef = ?3", userId, source, sourceRef) > 0;
    }

    /**
     * Gutschriften mit Punkten aus einer Quelle in einem Zeitraum, z. B. für Tageslimits.
     *
     * @param userId Person
     * @param source Quelle
     * @param from   Beginn, eingeschlossen
     * @param to     Ende, ausgeschlossen
     * @return Anzahl Gutschriften mit mehr als 0 Punkten
     */
    public long countRewarded(long userId, XpSource source, Instant from, Instant to) {
        return count("userId = ?1 and source = ?2 and points > 0 and createdAt >= ?3 and createdAt < ?4",
                userId, source, from, to);
    }

    /**
     * Summe aller Punkte einer Person.
     *
     * @param userId Person
     * @return Erfahrungspunkte insgesamt
     */
    public long totalPoints(long userId) {
        Long total = getEntityManager()
                .createQuery("select coalesce(sum(x.points), 0) from XpEvent x where x.userId = :userId", Long.class)
                .setParameter("userId", userId)
                .getSingleResult();
        return total == null ? 0 : total;
    }

    /**
     * Löscht die Gutschriften einer Referenz aus mehreren Quellen, z. B. wenn ein Eintrag gelöscht wird.
     *
     * @param userId    Person
     * @param sources   Quellen
     * @param sourceRef Referenz
     * @return Anzahl gelöschter Gutschriften
     */
    public long deleteBySources(long userId, Collection<XpSource> sources, String sourceRef) {
        return delete("userId = ?1 and source in ?2 and sourceRef = ?3", userId, sources, sourceRef);
    }
}
