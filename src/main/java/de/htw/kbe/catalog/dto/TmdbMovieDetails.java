package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Details eines Films von TMDB ({@code /movie/{id}}).
 *
 * @param id            TMDB-ID
 * @param title         Titel in der angefragten Sprache
 * @param originalTitle Originaltitel
 * @param overview      Beschreibung
 * @param releaseDate   Erscheinungsdatum im Format {@code yyyy-MM-dd}, kann leer sein
 * @param runtime       Laufzeit in Minuten
 * @param posterPath    Pfad zum Poster, ohne Basis-URL
 * @param voteAverage   Durchschnittsbewertung bei TMDB
 * @param genres        Genres des Films
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbMovieDetails(
        long id,
        String title,
        @JsonProperty("original_title") String originalTitle,
        String overview,
        @JsonProperty("release_date") String releaseDate,
        Integer runtime,
        @JsonProperty("poster_path") String posterPath,
        @JsonProperty("vote_average") Double voteAverage,
        List<TmdbGenre> genres) {
}
