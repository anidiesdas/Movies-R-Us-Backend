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
