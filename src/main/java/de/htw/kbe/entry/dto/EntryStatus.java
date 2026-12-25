package de.htw.kbe.entry.dto;

/**
 * Status eines Eintrags in der eigenen Filmliste.
 */
public enum EntryStatus {

    /** Gesehen. */
    WATCHED,

    /** Auf der Watchlist, noch nicht gesehen. */
    WATCHLIST,

    /** Angefangen und abgebrochen. */
    DROPPED
}
