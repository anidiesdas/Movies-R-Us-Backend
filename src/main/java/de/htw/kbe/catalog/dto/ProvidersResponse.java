package de.htw.kbe.catalog.dto;

import java.util.List;

/**
 * Wo ein Film in einem Land läuft. Die Daten stammen von JustWatch und müssen mit Quellenangabe
 * angezeigt werden ({@code attribution}).
 *
 * @param tmdbId             TMDB-ID des Films
 * @param country            Land als ISO-3166-1-Code
 * @param link               Link zur Übersicht bei TMDB bzw. JustWatch oder {@code null}
 * @param flatrate           im Abo enthalten
 * @param rent               zum Leihen
 * @param buy                zum Kaufen
 * @param availableCountries alle Länder, in denen der Film bei mindestens einem Anbieter läuft
 * @param attribution        Pflicht-Hinweis auf die Datenquelle
 */
public record ProvidersResponse(
        long tmdbId,
        String country,
        String link,
        List<Provider> flatrate,
        List<Provider> rent,
        List<Provider> buy,
        List<String> availableCountries,
        String attribution) {

    /** Quellenangabe, die das Frontend immer anzeigen muss. */
    public static final String ATTRIBUTION = "Anbieterdaten von JustWatch";

    /**
     * Ein Streaming-Anbieter.
     *
     * @param id      TMDB-Provider-ID, wie in den eigenen Streamingdiensten im Profil
     * @param name    Name, z. B. {@code Netflix}
     * @param logoUrl volle URL des Logos oder {@code null}
     */
    public record Provider(int id, String name, String logoUrl) {
    }
}
