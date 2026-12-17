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
}
