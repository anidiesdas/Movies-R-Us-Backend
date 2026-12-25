package de.htw.kbe.entry.dto;

import java.time.LocalDate;

/**
 * Ein gesehener Film einer Person, z. B. für Abzeichen.
 *
 * @param tmdbId    TMDB-ID
 * @param watchedOn Tag des letzten Sehens oder {@code null}
 */
public record WatchedMovie(long tmdbId, LocalDate watchedOn) {
}
