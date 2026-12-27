package de.htw.kbe.catalog.dto;

import java.time.LocalDate;
import java.util.Set;

/**
 * Merkmale eines gespeicherten Films für Regeln anderer Module, z. B. Meilensteine.
 *
 * @param tmdbId          TMDB-ID
 * @param releaseDate     Erscheinungsdatum oder {@code null}
 * @param cinemaDates     Kinostarts im Standardland, sonst das Erscheinungsdatum
 * @param runtime         Laufzeit in Minuten oder {@code null}
 * @param genreIds        TMDB-IDs der Genres
 * @param collectionId    TMDB-ID der Filmreihe oder {@code null}
 * @param language        Originalsprache als ISO-639-1-Code oder {@code null}
 * @param countries       Produktionsländer als ISO-3166-1-Codes
 * @param directorIds     TMDB-IDs der Regie
 * @param directedByWoman ob mindestens eine Frau Regie geführt hat
 * @param castIds         TMDB-IDs der Besetzung
 * @param voteAverage     Durchschnittsbewertung bei TMDB oder {@code null}
 * @param voteCount       Anzahl der Bewertungen bei TMDB oder {@code null}
 */
public record MovieFacts(
        long tmdbId,
        LocalDate releaseDate,
        Set<LocalDate> cinemaDates,
        Integer runtime,
        Set<Integer> genreIds,
        Long collectionId,
        String language,
        Set<String> countries,
        Set<Long> directorIds,
        boolean directedByWoman,
        Set<Long> castIds,
        Double voteAverage,
        Integer voteCount) {

    /**
     * Erscheinungsjahr.
     *
     * @return Jahr oder {@code null}
     */
    public Integer year() {
        return releaseDate == null ? null : releaseDate.getYear();
    }
}
