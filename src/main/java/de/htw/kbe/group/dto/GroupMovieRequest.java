package de.htw.kbe.group.dto;

import jakarta.validation.constraints.Positive;

/**
 * Einen Film zur Gruppe hinzufügen (nur Admin).
 *
 * @param tmdbId TMDB-ID des Films
 */
public record GroupMovieRequest(@Positive(message = "Bitte einen Film auswählen.") long tmdbId) {
}
