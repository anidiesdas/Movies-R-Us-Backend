package de.htw.kbe.entry.dto;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Einen schon gesehenen Film nochmal gesehen.
 *
 * @param watchedAt Zeitpunkt des erneuten Schauens; fehlt er, gilt der Zeitpunkt des Speicherns
 * @param version   zuletzt gelesene Version des Eintrags, damit ein doppelter Klick nicht zweimal zählt
 */
@Schema(description = "Film nochmal gesehen", example = """
        {"watchedAt": "2026-12-18T21:00:00Z", "version": 0}""")
public record EntryRewatchRequest(
        Instant watchedAt,
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) Long version) {
}
