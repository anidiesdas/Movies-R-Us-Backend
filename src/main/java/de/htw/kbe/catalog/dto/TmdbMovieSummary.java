package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Kurzform eines Films in Suchergebnissen von TMDB.
 *
 * @param id               TMDB-ID
 * @param title            Titel in der angefragten Sprache
 * @param originalTitle    Originaltitel
 * @param overview         Beschreibung
 * @param releaseDate      Erscheinungsdatum im Format {@code yyyy-MM-dd}, kann leer sein
 * @param posterPath       Pfad zum Poster, ohne Basis-URL
 * @param backdropPath     Pfad zum Hintergrundbild, ohne Basis-URL
 * @param genreIds         Genre-IDs
 * @param voteAverage      Durchschnittsbewertung bei TMDB
 * @param voteCount        Anzahl der Bewertungen
 * @param popularity       Beliebtheit laut TMDB
 * @param originalLanguage Originalsprache als ISO-639-1-Code
 */
public record TmdbMovieSummary(
        long id,
        String title,
        @JsonProperty("original_title") String originalTitle,
        String overview,
        @JsonProperty("release_date") String releaseDate,
        @JsonProperty("poster_path") String posterPath,
        @JsonProperty("backdrop_path") String backdropPath,
        @JsonProperty("genre_ids") List<Integer> genreIds,
        @JsonProperty("vote_average") double voteAverage,
        @JsonProperty("vote_count") int voteCount,
        double popularity,
        @JsonProperty("original_language") String originalLanguage) {
}
