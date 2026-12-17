package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Antwort von TMDB auf {@code /search/movie}.
 *
 * @param page         aktuelle Seite, beginnt bei 1
 * @param results      gefundene Filme
 * @param totalPages   Anzahl der Seiten
 * @param totalResults Anzahl aller Treffer
 */
public record TmdbSearchResponse(
        int page,
        List<TmdbMovieSummary> results,
        @JsonProperty("total_pages") int totalPages,
        @JsonProperty("total_results") int totalResults) {
}
