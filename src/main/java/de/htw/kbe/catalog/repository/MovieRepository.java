package de.htw.kbe.catalog.repository;

import de.htw.kbe.catalog.entity.Movie;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die zwischengespeicherten Filme von TMDB.
 */
@ApplicationScoped
public class MovieRepository implements PanacheRepository<Movie> {

    /**
     * Sucht einen Film über seine TMDB-ID.
     *
     * @param tmdbId TMDB-ID
     * @return der Film, falls zwischengespeichert
     */
    public Optional<Movie> findByTmdbId(long tmdbId) {
        return find("tmdbId", tmdbId).firstResultOptional();
    }

    /**
     * Gespeicherte Filme zu mehreren TMDB-IDs.
     *
     * @param tmdbIds TMDB-IDs
     * @return gefundene Filme
     */
    public List<Movie> findByTmdbIds(Collection<Long> tmdbIds) {
        return list("tmdbId in ?1", tmdbIds);
    }
}
