package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

/**
 * Streaming-Anbieter eines Films für alle Länder ({@code /movie/{id}/watch/providers}).
 * Die Daten stammen von JustWatch.
 *
 * @param id      TMDB-ID des Films
 * @param results Anbieter je Land, Schlüssel ist der ISO-3166-1-Code
 */
public record TmdbWatchProviders(long id, Map<String, Country> results) {

    /**
     * Anbieter in einem Land.
     *
     * @param link     Link zur Übersicht bei TMDB bzw. JustWatch
     * @param flatrate im Abo enthalten
     * @param rent     zum Leihen
     * @param buy      zum Kaufen
     */
    public record Country(String link, List<Provider> flatrate, List<Provider> rent, List<Provider> buy) {
    }

    /**
     * Ein Anbieter.
     *
     * @param id              TMDB-Provider-ID
     * @param name            Name, z. B. {@code Netflix}
     * @param logoPath        Pfad zum Logo
     * @param displayPriority Reihenfolge der Anzeige
     */
    public record Provider(
            @JsonProperty("provider_id") int id,
            @JsonProperty("provider_name") String name,
            @JsonProperty("logo_path") String logoPath,
            @JsonProperty("display_priority") int displayPriority) {
    }

    /**
     * Alle Anbieter eines Landes ({@code /watch/providers/movie}).
     *
     * @param results Anbieter
     */
    public record ProviderList(List<Provider> results) {
    }
}
