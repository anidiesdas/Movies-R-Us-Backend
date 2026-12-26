package de.htw.kbe.social.repository;

import de.htw.kbe.social.entity.ProfileComment;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Zugriff auf Kommentare auf Profilen.
 */
@ApplicationScoped
public class ProfileCommentRepository implements PanacheRepository<ProfileComment> {

    /**
     * Kommentare auf einem Profil, neueste zuerst.
     *
     * @param profileUserId Person, deren Profil es ist
     * @return Abfrage zum Blättern
     */
    public PanacheQuery<ProfileComment> findByProfile(long profileUserId) {
        return find("profileUserId", Sort.descending("createdAt").and("id", Sort.Direction.Descending),
                profileUserId);
    }
}
