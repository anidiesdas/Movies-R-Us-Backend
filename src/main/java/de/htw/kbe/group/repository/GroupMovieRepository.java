package de.htw.kbe.group.repository;

import de.htw.kbe.group.entity.GroupMovie;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die Gruppenfilme.
 */
@ApplicationScoped
public class GroupMovieRepository implements PanacheRepository<GroupMovie> {

    /**
     * Gruppenfilme, neueste zuerst.
     *
     * @param groupId Gruppe
     * @return Gruppenfilme
     */
    public List<GroupMovie> listByGroup(long groupId) {
        return list("groupId", Sort.descending("createdAt").and("id", Sort.Direction.Descending), groupId);
    }

    /**
     * Ein Gruppenfilm.
     *
     * @param groupId Gruppe
     * @param tmdbId  TMDB-ID
     * @return Gruppenfilm, falls vorhanden
     */
    public Optional<GroupMovie> findByGroupAndMovie(long groupId, long tmdbId) {
        return find("groupId = ?1 and tmdbId = ?2", groupId, tmdbId).firstResultOptional();
    }
}
