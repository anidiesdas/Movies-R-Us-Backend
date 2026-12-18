package de.htw.kbe.entry.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eintrag ändern. Alle Felder werden vollständig ersetzt.
 *
 * @param status    neuer Status; von {@code WATCHLIST} zu {@code WATCHED} bleibt es derselbe Eintrag
 * @param rating    Sterne (0,5 bis 5 in halben Schritten), nur bei {@code WATCHED}
 * @param watchedAt Zeitpunkt des Schauens, nur bei {@code WATCHED}; fehlt er, gilt der Zeitpunkt des Speicherns
 * @param tags      eigene Schlagwörter
 * @param version   Version, die das Gerät zuletzt gelesen hat (Optimistic Locking)
 */
@Schema(description = "Eintrag ändern", example = """
        {"status": "WATCHED", "rating": 4.0, "watchedAt": "2026-12-17T20:15:00Z", "tags": ["kino"], "version": 0}""")
public record EntryUpdateRequest(
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) EntryStatus status,
        @DecimalMin(value = EntryRules.RATING_MIN, message = EntryRules.RATING_MESSAGE)
        @DecimalMax(value = EntryRules.RATING_MAX, message = EntryRules.RATING_MESSAGE)
        BigDecimal rating,
        Instant watchedAt,
        @Size(max = EntryRules.TAGS_MAX, message = EntryRules.TAGS_MESSAGE)
        List<@NotNull @Size(max = EntryRules.TAG_LENGTH_MAX, message = EntryRules.TAG_LENGTH_MESSAGE) String> tags,
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) @PositiveOrZero Long version) {
}
