package de.htw.kbe.entry.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Ein Film aus der Liste einer Person für Regeln anderer Module, z. B. Meilensteine.
 *
 * @param tmdbId       TMDB-ID
 * @param status       Status in der Liste
 * @param watchedOn    Tag des letzten Sehens oder {@code null}
 * @param rating       Bewertung oder {@code null}
 * @param rewatchCount wie oft er erneut gesehen wurde
 * @param tags         Tags
 */
public record ListedMovie(long tmdbId, EntryStatus status, LocalDate watchedOn, BigDecimal rating, int rewatchCount,
        List<String> tags) {
}
