package de.htw.kbe.catalog.dto;

import java.util.Set;

/**
 * Eine Filmreihe mit den Teilen, die schon erschienen sind.
 *
 * @param id              TMDB-ID der Reihe
 * @param name            Name der Reihe
 * @param releasedPartIds TMDB-IDs der Teile mit Erscheinungsdatum bis heute
 */
public record CollectionFacts(long id, String name, Set<Long> releasedPartIds) {
}
