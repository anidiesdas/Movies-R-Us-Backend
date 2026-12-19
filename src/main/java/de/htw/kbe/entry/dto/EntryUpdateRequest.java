package de.htw.kbe.entry.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eintrag ändern. Alle Felder werden vollständig ersetzt.
 *
 * @param status    neuer Status; von {@code WATCHLIST} zu {@code WATCHED} bleibt es derselbe Eintrag
 * @param rating    Sterne (0,5 bis 5 in halben Schritten), nur bei {@code WATCHED}
 * @param watchedOn Datum des Schauens, nur bei {@code WATCHED}; fehlt es, bleibt das bisherige oder gilt der Tag des
 *                  Speicherns
 * @param tags      eigene Schlagwörter
 * @param version   Version, die das Gerät zuletzt gelesen hat (Optimistic Locking)
 */
@Schema(description = "Eintrag ändern", example = """
        {"status": "WATCHED", "rating": 4.0, "watchedOn": "2026-12-17", "tags": ["kino"], "version": 0}""")
public record EntryUpdateRequest(
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) EntryStatus status,
        @DecimalMin(value = EntryRules.RATING_MIN, message = EntryRules.RATING_MESSAGE)
        @DecimalMax(value = EntryRules.RATING_MAX, message = EntryRules.RATING_MESSAGE)
        BigDecimal rating,
        LocalDate watchedOn,
        @Size(max = EntryRules.TAGS_MAX, message = EntryRules.TAGS_MESSAGE)
        List<@NotNull @Size(max = EntryRules.TAG_LENGTH_MAX, message = EntryRules.TAG_LENGTH_MESSAGE) String> tags,
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) @PositiveOrZero Long version) {
}
