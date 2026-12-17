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
}
