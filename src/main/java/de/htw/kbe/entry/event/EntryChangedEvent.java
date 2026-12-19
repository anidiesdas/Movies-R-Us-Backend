package de.htw.kbe.entry.event;

import de.htw.kbe.entry.dto.EntryStatus;

/**
 * Ein Eintrag wurde angelegt oder geändert (auch „nochmal gesehen“). Wird synchron in derselben
 * Transaktion gefeuert, nachdem der Eintrag gespeichert ist.
 *
 * @param userId  Person
 * @param entryId ID des Eintrags
 * @param tmdbId  TMDB-ID des Films
 * @param status  neuer Status
 * @param rated   {@code true}, wenn der Eintrag jetzt eine Bewertung hat
 */
public record EntryChangedEvent(long userId, long entryId, long tmdbId, EntryStatus status, boolean rated) {
}
