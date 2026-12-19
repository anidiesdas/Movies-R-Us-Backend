package de.htw.kbe.entry.event;

/**
 * Ein Eintrag wurde gelöscht. Wird synchron in derselben Transaktion gefeuert.
 *
 * @param userId  Person
 * @param entryId ID des gelöschten Eintrags
 */
public record EntryDeletedEvent(long userId, long entryId) {
}
