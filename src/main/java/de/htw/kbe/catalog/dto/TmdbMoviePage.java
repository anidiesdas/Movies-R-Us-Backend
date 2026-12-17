package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Eine Seite mit Filmen von TMDB, z. B. aus {@code /search/movie} oder {@code /movie/popular}.
 *
 * @param page         aktuelle Seite, beginnt bei 1
 * @param results      Filme dieser Seite
 * @param totalPages   Anzahl der Seiten
 * @param totalResults Anzahl aller Treffer
 */
public record TmdbMoviePage(
        int page,
        List<TmdbMovieSummary> results,
        @JsonProperty("total_pages") int totalPages,
        @JsonProperty("total_results") int totalResults) {
}
