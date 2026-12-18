package de.htw.kbe.entry.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Film in die eigene Liste eintragen.
 *
 * @param tmdbId    TMDB-ID des Films
 * @param status    {@code WATCHED}, {@code WATCHLIST} oder {@code DROPPED}
 * @param rating    Sterne (0,5 bis 5 in halben Schritten), nur bei {@code WATCHED}
 * @param watchedAt Zeitpunkt des Schauens, nur bei {@code WATCHED}; fehlt er, gilt der Zeitpunkt des Speicherns
 * @param tags      eigene Schlagwörter, höchstens 10 mit je höchstens 30 Zeichen
 */
@Schema(description = "Film eintragen", example = """
        {"tmdbId": 157336, "status": "WATCHED", "rating": 4.5, "watchedAt": "2026-12-17T20:15:00Z",
         "tags": ["kino", "mit freunden"]}""")
public record EntryCreateRequest(
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) @Positive Long tmdbId,
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) EntryStatus status,
        @DecimalMin(value = EntryRules.RATING_MIN, message = EntryRules.RATING_MESSAGE)
        @DecimalMax(value = EntryRules.RATING_MAX, message = EntryRules.RATING_MESSAGE)
        BigDecimal rating,
        Instant watchedAt,
        @Size(max = EntryRules.TAGS_MAX, message = EntryRules.TAGS_MESSAGE)
        List<@NotNull @Size(max = EntryRules.TAG_LENGTH_MAX, message = EntryRules.TAG_LENGTH_MESSAGE) String> tags) {
}
