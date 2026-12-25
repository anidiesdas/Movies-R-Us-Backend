package de.htw.kbe.entry.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Einen schon gesehenen Film nochmal gesehen.
 *
 * @param watchedOn Datum des erneuten Schauens; fehlt es, gilt der Tag des Speicherns
 * @param version   zuletzt gelesene Version des Eintrags, damit ein doppelter Klick nicht zweimal zählt
 */
@Schema(description = "Film nochmal gesehen", example = """
        {"watchedOn": "2026-12-18", "version": 0}""")
public record EntryRewatchRequest(
        LocalDate watchedOn,
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) Long version) {
}
