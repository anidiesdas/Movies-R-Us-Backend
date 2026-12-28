package de.htw.kbe.user.dto;

/**
 * Regeln für Konten, die Requests von {@code auth} und {@code user} gemeinsam nutzen.
 */
public final class AccountRules {

    /** Mindestlänge eines Passworts. */
    public static final int PASSWORD_MIN = 10;

    /** Höchstlänge eines Passworts. */
    public static final int PASSWORD_MAX = 128;

    /**
     * Erlaubter Nutzername: 3 bis 30 Zeichen aus Buchstaben ohne Umlaute und Akzente, Zahlen, Punkt und
     * Unterstrich; kein Punkt am Anfang oder Ende, keine zwei Punkte hintereinander. Groß geschriebene Buchstaben
     * sind erlaubt und werden klein gespeichert.
     */
    public static final String USERNAME_PATTERN = "^(?!\\.)(?!.*\\.\\.)(?!.*\\.$)[A-Za-z0-9._]{3,30}$";

    /** Höchstlänge einer E-Mail-Adresse. */
    public static final int EMAIL_MAX = 254;

    /** Meldung für ein zu kurzes oder zu langes Passwort. */
    public static final String PASSWORD_SIZE_MESSAGE = "Das Passwort muss 10 bis 128 Zeichen lang sein.";

    /** Meldung für ein zu langes bisheriges Passwort, etwa beim Ändern oder Löschen. */
    public static final String PASSWORD_TOO_LONG_MESSAGE = "Das Passwort darf höchstens 128 Zeichen lang sein.";

    /** Meldung für einen ungültigen Nutzernamen. */
    public static final String USERNAME_MESSAGE = "Der Nutzername darf nur Buchstaben ohne Umlaute, Zahlen, Punkte "
            + "und Unterstriche enthalten (3 bis 30 Zeichen), nicht mit einem Punkt beginnen oder enden und keine "
            + "zwei Punkte hintereinander haben.";

    /** Meldung für einen Nutzernamen, den schon jemand hat. */
    public static final String USERNAME_TAKEN_MESSAGE = "Dieser Nutzername ist schon vergeben.";

    /** Höchstlänge von Vor- und Nachname. */
    public static final int NAME_MAX = 50;

    /**
     * Erlaubter Vor- oder Nachname: beginnt mit einem Buchstaben (auch mit Umlaut oder Akzent), danach Buchstaben,
     * Leerzeichen, Bindestriche, Punkte und Apostrophe; Leerzeichen am Rand entfernt der Service.
     */
    public static final String NAME_PATTERN = "^\\s*[\\p{L}][\\p{L}\\p{M} .'\\-]*$";

    /** Meldung für einen ungültigen Vor- oder Nachnamen. */
    public static final String NAME_MESSAGE = "Der Name darf nur Buchstaben, Leerzeichen, Bindestriche, Punkte "
            + "und Apostrophe enthalten und muss mit einem Buchstaben beginnen (höchstens 50 Zeichen).";

    /** Meldung für ein Geburtsdatum in der Zukunft. */
    public static final String BIRTH_DATE_FUTURE_MESSAGE = "Das Geburtsdatum darf nicht in der Zukunft liegen.";

    /** Meldung für ein Geburtsdatum vor 1900. */
    public static final String BIRTH_DATE_INVALID_MESSAGE = "Bitte gib ein gültiges Geburtsdatum an.";

    /** Meldung für ein Geburtsdatum unter dem Mindestalter; {@code %d} ist das Alter in Jahren. */
    public static final String TOO_YOUNG_MESSAGE = "Du musst mindestens %d Jahre alt sein.";

    /** Meldung für ein fehlendes Pflichtfeld. */
    public static final String REQUIRED_MESSAGE = "Bitte ausfüllen.";

    private AccountRules() {
    }
}
