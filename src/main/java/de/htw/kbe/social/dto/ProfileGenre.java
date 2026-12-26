package de.htw.kbe.social.dto;

import java.math.BigDecimal;

/**
 * Ein Genre im Geschmack einer Person.
 *
 * @param tmdbId        TMDB-ID des Genres
 * @param name          Name des Genres
 * @param count         gesehene Filme dieses Genres
 * @param averageRating durchschnittliche Bewertung dieser Filme oder {@code null}
 */
public record ProfileGenre(int tmdbId, String name, long count, BigDecimal averageRating) {
}
