package de.htw.kbe.user.dto;

/**
 * Regeln für Konten, die Requests von {@code auth} und {@code user} gemeinsam nutzen.
 */
public final class AccountRules {

    /** Mindestlänge eines Passworts. */
    public static final int PASSWORD_MIN = 10;

    /** Höchstlänge eines Passworts. */
    public static final int PASSWORD_MAX = 128;

    /** Mindestlänge des Anzeigenamens. */
    public static final int DISPLAY_NAME_MIN = 2;

    /** Höchstlänge des Anzeigenamens. */
    public static final int DISPLAY_NAME_MAX = 30;

    /** Höchstlänge einer E-Mail-Adresse. */
    public static final int EMAIL_MAX = 254;

    /** Meldung für ein zu kurzes oder zu langes Passwort. */
    public static final String PASSWORD_SIZE_MESSAGE = "Das Passwort muss 10 bis 128 Zeichen lang sein.";

    /** Meldung für einen ungültigen Anzeigenamen. */
    public static final String DISPLAY_NAME_SIZE_MESSAGE = "Der Anzeigename muss 2 bis 30 Zeichen lang sein.";

    /** Meldung für ein fehlendes Pflichtfeld. */
    public static final String REQUIRED_MESSAGE = "Bitte ausfüllen.";

    private AccountRules() {
    }
}
