package de.htw.kbe.discovery.dto;

/**
 * Arten von Merkmalen im Geschmacksprofil.
 */
public enum TasteCategory {

    /** Genre, Schlüssel ist die TMDB-ID. */
    GENRE,

    /** Jahrzehnt, Schlüssel ist das erste Jahr, z. B. {@code 1990}. */
    DECADE,

    /** Stichwort, Schlüssel ist die TMDB-ID. */
    KEYWORD,

    /** Regie, Schlüssel ist die TMDB-ID der Person. */
    DIRECTOR,

    /** Hauptrolle, Schlüssel ist die TMDB-ID der Person. */
    ACTOR
}
