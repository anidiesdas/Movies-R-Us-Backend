package de.htw.kbe.entry.dto;

/**
 * Regeln für Einträge, gemeinsam genutzt von Requests und {@code EntryService}.
 */
public final class EntryRules {

    /** Kleinste Bewertung in Punkten. */
    public static final String RATING_MIN = "0";

    /** Größte Bewertung in Punkten. */
    public static final String RATING_MAX = "10";

    /** Höchstzahl an Tags je Eintrag. */
    public static final int TAGS_MAX = 10;

    /** Höchstlänge eines Tags. */
    public static final int TAG_LENGTH_MAX = 30;

    /** Meldung für eine Bewertung außerhalb von 0 bis 10 Punkten oder nicht in halben Schritten. */
    public static final String RATING_MESSAGE =
            "Die Bewertung muss zwischen 0 und 10 Punkten in halben Schritten liegen.";

    /** Meldung für zu viele Tags. */
    public static final String TAGS_MESSAGE = "Höchstens 10 Tags.";

    /** Meldung für einen zu langen Tag. */
    public static final String TAG_LENGTH_MESSAGE = "Ein Tag darf höchstens 30 Zeichen lang sein.";

    /** Meldung für ein fehlendes Pflichtfeld. */
    public static final String REQUIRED_MESSAGE = "Bitte ausfüllen.";

    private EntryRules() {
    }
}
