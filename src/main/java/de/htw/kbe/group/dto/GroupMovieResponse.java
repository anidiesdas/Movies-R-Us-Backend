package de.htw.kbe.group.dto;

import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import java.time.Instant;

/**
 * Ein Gruppenfilm mit Kurzform des Films.
 *
 * @param tmdbId          TMDB-ID
 * @param addedByUserId   wer ihn hinzugefügt hat, {@code null} bei gelöschtem Konto
 * @param addedByUsername Nutzername dieser Person oder {@code null}
 * @param addedAt         Zeitpunkt
 * @param movie           Kurzform des Films; {@code null}, wenn TMDB gerade nicht erreichbar ist
 */
public record GroupMovieResponse(
        long tmdbId,
        Long addedByUserId,
        String addedByUsername,
        Instant addedAt,
        MovieSummaryResponse movie) {
}
