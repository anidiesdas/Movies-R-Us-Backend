package de.htw.kbe.entry.dto;

import java.time.LocalDate;

/**
 * Ein gesehener Film einer Person, z. B. für Abzeichen.
 *
 * @param tmdbId    TMDB-ID
 * @param watchedOn Tag des letzten Sehens oder {@code null}
 * @param rated     ob die Person den Film bewertet hat
 */
public record WatchedMovie(long tmdbId, LocalDate watchedOn, boolean rated) {
}
