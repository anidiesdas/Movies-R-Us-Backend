package de.htw.kbe.catalog.dto;

import java.util.List;

/**
 * Antwort von TMDB auf {@code /genre/movie/list}.
 *
 * @param genres alle Filmgenres
 */
public record TmdbGenreList(List<TmdbGenre> genres) {
}
