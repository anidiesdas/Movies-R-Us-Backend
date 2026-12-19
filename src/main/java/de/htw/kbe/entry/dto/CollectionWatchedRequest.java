package de.htw.kbe.entry.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Alle erschienenen Teile einer Filmreihe als gesehen markieren.
 *
 * @param collectionId TMDB-ID der Filmreihe
 * @param watchedOn    Datum für alle neu als gesehen markierten Teile; fehlt es, gilt der Tag des Speicherns
 */
@Schema(description = "Filmreihe als gesehen markieren", example = """
        {"collectionId": 10, "watchedOn": null}""")
public record CollectionWatchedRequest(
        @NotNull(message = EntryRules.REQUIRED_MESSAGE) @Positive Long collectionId,
        LocalDate watchedOn) {
}
