package de.htw.kbe.gamification.dto;

/**
 * Regeln für Eingaben in der Verwaltung von Meilensteinen und Cosmetics; dieselben Grenzen prüft die
 * Datenbank in {@code V12__verwaltung.sql}.
 */
public final class ManagementRules {

    /** Schlüssel eines Meilensteins, z. B. {@code MOVIES_250}. */
    public static final String MILESTONE_KEY_PATTERN = "[A-Z][A-Z0-9_]{1,39}";
    /** Meldung zu {@link #MILESTONE_KEY_PATTERN}. */
    public static final String MILESTONE_KEY_MESSAGE =
            "Bitte einen Schlüssel aus Großbuchstaben, Ziffern und Unterstrichen angeben, z. B. MOVIES_250.";
    /** Schlüssel eines Cosmetics, z. B. {@code hair_popcorn_bun}: klein, mit Unterstrich nach der Ebene. */
    public static final String COSMETIC_KEY_PATTERN = "(?=.{3,60}$)[a-z][a-z0-9]*_[a-z0-9_]+";
    /** Meldung zu {@link #COSMETIC_KEY_PATTERN}. */
    public static final String COSMETIC_KEY_MESSAGE =
            "Bitte einen Schlüssel aus Kleinbuchstaben, Ziffern und Unterstrichen angeben, z. B. hair_popcorn_bun.";
    /** Höchstens so viele Zeichen je Name. */
    public static final int NAME_MAX = 60;
    /** Meldung zu {@link #NAME_MAX}. */
    public static final String NAME_MESSAGE = "Ein Name darf höchstens 60 Zeichen lang sein.";
    /** Kleinster Zielwert. */
    public static final int TARGET_MIN = 1;
    /** Größter Zielwert. */
    public static final int TARGET_MAX = 100_000;
    /** Meldung zu Zielwerten außerhalb der Grenzen. */
    public static final String TARGET_MESSAGE = "Bitte einen Zielwert von 1 bis 100000 angeben.";

    private ManagementRules() {
    }
}
