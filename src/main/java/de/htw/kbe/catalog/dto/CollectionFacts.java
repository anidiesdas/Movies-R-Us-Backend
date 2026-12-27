package de.htw.kbe.catalog.dto;

import java.util.List;

/**
 * Eine Filmreihe mit den Teilen, die schon erschienen sind.
 *
 * @param id              TMDB-ID der Reihe
 * @param name            Name der Reihe
 * @param releasedPartIds TMDB-IDs der Teile mit Erscheinungsdatum bis heute, ältester zuerst
 */
public record CollectionFacts(long id, String name, List<Long> releasedPartIds) {
}
