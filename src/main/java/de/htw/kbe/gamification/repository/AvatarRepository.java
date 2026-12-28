package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.Avatar;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die Avatare.
 */
@ApplicationScoped
public class AvatarRepository implements PanacheRepository<Avatar> {

    private static final String USER = "userId";
    /** Namensraum der Sperren für {@code pg_advisory_xact_lock}, damit sie nicht mit anderen kollidieren. */
    private static final int LOCK_NAMESPACE = 0x41564154;

    /**
     * Aktiver Avatar einer Person, also ihr Profilbild.
     *
     * @param userId Person
     * @return Avatar, falls schon einer gespeichert ist
     */
    public Optional<Avatar> findByUser(long userId) {
        return find("userId = ?1 and active = true", userId).firstResultOptional();
    }

    /**
     * Alle Avatare einer Person in der Reihenfolge, in der sie entstanden sind.
     *
     * @param userId Person
     * @return Avatare, ältester zuerst
     */
    public List<Avatar> listByUser(long userId) {
        return find(USER, Sort.ascending("createdAt").and("id"), userId).list();
    }

    /**
     * Ein eigener Avatar.
     *
     * @param userId Person
     * @param id     ID des Avatars
     * @return Avatar, wenn er der Person gehört
     */
    public Optional<Avatar> findOwn(long userId, long id) {
        return find("id = ?1 and userId = ?2", id, userId).firstResultOptional();
    }

    /**
     * Eigene Avatare mit diesen IDs; fremde und unbekannte IDs fehlen in der Liste.
     *
     * @param userId Person
     * @param ids    IDs der Avatare
     * @return gefundene Avatare
     */
    public List<Avatar> findOwn(long userId, Collection<Long> ids) {
        return find("userId = ?1 and id in ?2", userId, ids).list();
    }

    /**
     * Anzahl der Avatare einer Person.
     *
     * @param userId Person
     * @return Anzahl
     */
    public long countByUser(long userId) {
        return count(USER, userId);
    }

    /**
     * Sperrt die Avatare einer Person bis zum Ende der Transaktion. So laufen gleichzeitige Anfragen derselben
     * Person nacheinander: Die Höchstzahl lässt sich nicht durch zwei Anfragen im selben Moment überschreiten, und
     * es wird nie mehr als ein Avatar aktiv. IDs über dem Bereich von {@code integer} teilen sich eine Sperre mit
     * einer anderen Person; das macht nur langsamer, nie falsch.
     *
     * @param userId Person
     */
    public void lockForUser(long userId) {
        getEntityManager()
                .createNativeQuery("select 1 from (select pg_advisory_xact_lock(:namespace,"
                        + " cast(mod(:userId, 2147483647) as integer))) as locked")
                .setParameter("namespace", LOCK_NAMESPACE)
                .setParameter(USER, userId)
                .getSingleResult();
    }
}
