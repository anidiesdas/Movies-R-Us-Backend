package de.htw.kbe.catalog.repository;

import de.htw.kbe.catalog.entity.Keyword;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/**
 * Zugriff auf die gespeicherten Stichwörter.
 */
@ApplicationScoped
public class KeywordRepository implements PanacheRepository<Keyword> {

    /**
     * Sucht ein Stichwort über seine TMDB-ID.
     *
     * @param tmdbId Stichwort-ID bei TMDB
     * @return das Stichwort, falls gespeichert
     */
    public Optional<Keyword> findByTmdbId(int tmdbId) {
        return find("tmdbId", tmdbId).firstResultOptional();
    }

    /**
     * Sucht das Stichwort und legt es an, wenn es noch fehlt. Gleichzeitige Anfragen erzeugen keinen Fehler, weil die
     * Datenbank doppelte Zeilen still verwirft.
     *
     * @param tmdbId ID bei TMDB
     * @param name   Name
     * @return das Stichwort
     */
    public Keyword findOrCreate(int tmdbId, String name) {
        return findByTmdbId(tmdbId).orElseGet(() -> {
            getEntityManager().createNativeQuery("""
                    insert into keywords (tmdb_id, name) values (:tmdbId, :name)
                    on conflict (tmdb_id) do nothing""")
                    .setParameter("tmdbId", tmdbId)
                    .setParameter("name", name)
                    .executeUpdate();
            return findByTmdbId(tmdbId).orElseThrow();
        });
    }
}
