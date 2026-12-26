package de.htw.kbe.social.dto;

import java.math.BigDecimal;

/**
 * Die wichtigsten Statistiken.
 *
 * @param watchedThisYear gesehene Filme im laufenden Jahr (nach Gesehen-Datum, sonst Tag des Eintragens)
 * @param averageRating   durchschnittliche Bewertung in Sternen, auf zwei Stellen, oder {@code null}
 * @param minutesWatched  Laufzeit aller gesehenen Filme samt erneutem Sehen; Filme ohne Laufzeit zählen nicht
 * @param rewatches       wie oft Filme erneut gesehen wurden
 */
public record ProfileStats(long watchedThisYear, BigDecimal averageRating, long minutesWatched, long rewatches) {
}
