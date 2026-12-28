package de.htw.kbe.entry.dto;

import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Eintrag der eigenen Filmliste.
 *
 * @param id           ID des Eintrags
 * @param tmdbId       TMDB-ID des Films
 * @param status       Status
 * @param rating       Punkte (0 bis 10) oder {@code null}
 * @param watchedOn    Datum des Schauens (ohne Uhrzeit) oder {@code null}
 * @param rewatchCount wie oft der Film erneut gesehen wurde
 * @param tags         eigene Schlagwörter, klein geschrieben
 * @param version      Version für Optimistic Locking; beim Ändern mitschicken
 * @param createdAt    Zeitpunkt, an dem der Film gespeichert wurde
 * @param updatedAt    Zeitpunkt der letzten Änderung
 * @param movie        Kurzform des Films; {@code null}, wenn TMDB gerade nicht erreichbar ist
 */
@Schema(description = "Eintrag der eigenen Filmliste", example = """
        {"id": 1, "tmdbId": 157336, "status": "WATCHED", "rating": 8.5, "watchedOn": "2026-12-17",
         "rewatchCount": 0, "tags": ["kino"], "version": 0, "createdAt": "2026-12-17T22:41:09Z",
         "updatedAt": "2026-12-17T22:41:09Z",
         "movie": {"tmdbId": 157336, "title": "Interstellar", "originalTitle": "Interstellar", "year": 2014,
                   "releaseDate": "2014-11-05", "overview": "…", "posterUrl": null, "backdropUrl": null,
                   "voteAverage": 8.4}}""")
public record EntryResponse(
        long id,
        long tmdbId,
        EntryStatus status,
        BigDecimal rating,
        LocalDate watchedOn,
        int rewatchCount,
        List<String> tags,
        long version,
        Instant createdAt,
        Instant updatedAt,
        MovieSummaryResponse movie) {
}
