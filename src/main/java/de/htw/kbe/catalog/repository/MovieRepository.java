package de.htw.kbe.catalog.repository;

import de.htw.kbe.catalog.entity.MovieEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Zugriff auf die zwischengespeicherten Filme von TMDB.
 */
@ApplicationScoped
public class MovieRepository implements PanacheRepositoryBase<MovieEntity, Long> {
}
