package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.AvatarLook;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die gespeicherten Outfits.
 */
@ApplicationScoped
public class AvatarLookRepository implements PanacheRepository<AvatarLook> {

    private static final String USER = "userId";
    /** Namensraum der Sperren für {@code pg_advisory_xact_lock}, damit sie nicht mit anderen kollidieren. */
    private static final int LOCK_NAMESPACE = 0x4C4F4F4B;

    /**
     * Outfits einer Person, neueste zuerst.
     *
     * @param userId Person
     * @return Outfits
     */
    public List<AvatarLook> listByUser(long userId) {
        return find(USER, Sort.descending("createdAt").and("id", Sort.Direction.Descending), userId).list();
    }

    /**
     * Sperrt die Outfits einer Person bis zum Ende der Transaktion. So laufen gleichzeitige Anfragen derselben
     * Person nacheinander, und die Höchstzahl lässt sich nicht durch zwei Anfragen im selben Moment überschreiten.
     * IDs über dem Bereich von {@code integer} teilen sich eine Sperre mit einer anderen Person; das macht nur
     * langsamer, nie falsch.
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

    /**
     * Anzahl der Outfits einer Person.
     *
     * @param userId Person
     * @return Anzahl
     */
    public long countByUser(long userId) {
        return count(USER, userId);
    }

    /**
     * Ein eigenes Outfit.
     *
     * @param userId Person
     * @param id     ID des Outfits
     * @return Outfit, wenn es der Person gehört
     */
    public Optional<AvatarLook> findOwn(long userId, long id) {
        return find("id = ?1 and userId = ?2", id, userId).firstResultOptional();
    }
}
