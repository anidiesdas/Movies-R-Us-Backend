package de.htw.kbe.entry.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Kurzform eines Eintrags für Auswertungen anderer Module, z. B. das Geschmacksprofil.
 *
 * @param tmdbId       TMDB-ID
 * @param status       Status
 * @param rating       Punkte von 0 bis 10 oder {@code null}
 * @param watchedOn    Tag des letzten Sehens oder {@code null}
 * @param rewatchCount wie oft der Film erneut gesehen wurde
 * @param createdAt    Zeitpunkt, an dem der Film gespeichert wurde
 */
public record EntryFacts(long tmdbId, EntryStatus status, BigDecimal rating, LocalDate watchedOn, int rewatchCount,
        Instant createdAt) {
}
