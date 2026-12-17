package de.htw.kbe.catalog.dto;

/**
 * Ein Genre, wie TMDB es liefert.
 *
 * @param id   Genre-ID bei TMDB
 * @param name Name des Genres in der angefragten Sprache
 */
public record TmdbGenre(long id, String name) {
}
