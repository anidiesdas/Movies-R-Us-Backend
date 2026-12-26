package de.htw.kbe.catalog.dto;

import java.util.Set;

/**
 * Merkmale eines gespeicherten Films für Regeln anderer Module, z. B. Abzeichen.
 *
 * @param tmdbId       TMDB-ID
 * @param year         Erscheinungsjahr oder {@code null}
 * @param genreIds     TMDB-IDs der Genres
 * @param collectionId TMDB-ID der Filmreihe oder {@code null}
 * @param runtime      Laufzeit in Minuten oder {@code null}
 */
public record MovieFacts(long tmdbId, Integer year, Set<Integer> genreIds, Long collectionId, Integer runtime) {
}
