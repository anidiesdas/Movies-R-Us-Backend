package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.XpEvent;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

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
     * Löscht alle Gutschriften einer Quelle, deren Referenz mit einem Präfix beginnt, z. B. jedes erneute Sehen
     * eines Eintrags ({@code 12:1}, {@code 12:2} …).
     *
     * @param userId Person
     * @param source Quelle
     * @param prefix Anfang der Referenz
     * @return Anzahl gelöschter Gutschriften
     */
    public long deleteByRefPrefix(long userId, XpSource source, String prefix) {
        return delete("userId = ?1 and source = ?2 and sourceRef like ?3", userId, source, prefix + "%");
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
     * Gutgeschriebene Punkte einer Quelle je Referenz, z. B. je Meilenstein.
     *
     * @param userId Person
     * @param source Quelle
     * @return Referenz → Punkte
     */
    public Map<String, Integer> pointsByRef(long userId, XpSource source) {
        return list("userId = ?1 and source = ?2", userId, source).stream()
                .collect(Collectors.toMap(XpEvent::getSourceRef, XpEvent::getPoints));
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
