package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Eine Filmreihe von TMDB ({@code /collection/{id}}).
 *
 * @param id           ID der Filmreihe
 * @param name         Name
 * @param overview     Beschreibung
 * @param posterPath   Pfad zum Poster
 * @param backdropPath Pfad zum Hintergrundbild
 * @param parts        alle Filme der Reihe
 */
public record TmdbCollection(
        long id,
        String name,
        String overview,
        @JsonProperty("poster_path") String posterPath,
        @JsonProperty("backdrop_path") String backdropPath,
        List<TmdbMovieSummary> parts) {
}
