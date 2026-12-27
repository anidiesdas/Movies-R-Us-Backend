package de.htw.kbe.catalog.repository;

import de.htw.kbe.catalog.entity.Genre;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/**
 * Zugriff auf die gespeicherten Genres.
 */
@ApplicationScoped
public class GenreRepository implements PanacheRepository<Genre> {

    /**
     * Sucht ein Genre über seine TMDB-ID.
     *
     * @param tmdbId Genre-ID bei TMDB
     * @return das Genre, falls gespeichert
     */
    public Optional<Genre> findByTmdbId(int tmdbId) {
        return find("tmdbId", tmdbId).firstResultOptional();
    }

    /**
     * Sucht das Genre und legt es an, wenn es noch fehlt. Gleichzeitige Anfragen erzeugen keinen Fehler, weil die
     * Datenbank doppelte Zeilen still verwirft.
     *
     * @param tmdbId ID bei TMDB
     * @param name   Name
     * @return das Genre
     */
    public Genre findOrCreate(int tmdbId, String name) {
        return findByTmdbId(tmdbId).orElseGet(() -> {
            getEntityManager().createNativeQuery("""
                    insert into genres (tmdb_id, name) values (:tmdbId, :name)
                    on conflict (tmdb_id) do nothing""")
                    .setParameter("tmdbId", tmdbId)
                    .setParameter("name", name)
                    .executeUpdate();
            return findByTmdbId(tmdbId).orElseThrow();
        });
    }
}
