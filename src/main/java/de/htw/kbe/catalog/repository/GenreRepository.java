package de.htw.kbe.catalog.repository;

import de.htw.kbe.catalog.entity.GenreEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Zugriff auf die gespeicherten Genres.
 */
@ApplicationScoped
public class GenreRepository implements PanacheRepositoryBase<GenreEntity, Integer> {
}
