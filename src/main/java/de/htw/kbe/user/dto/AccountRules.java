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

    /** Meldung für ein fehlendes Pflichtfeld. */
    public static final String REQUIRED_MESSAGE = "Bitte ausfüllen.";

    private AccountRules() {
    }
}
