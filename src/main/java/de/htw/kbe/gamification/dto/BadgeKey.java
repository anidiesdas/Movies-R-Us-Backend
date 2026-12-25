package de.htw.kbe.gamification.dto;

/**
 * Alle Abzeichen mit ihrem Ziel. Die Reihenfolge ist die Reihenfolge in der Anzeige.
 *
 * <p>Abzeichen mit {@code available = false} hängen an Funktionen, die es noch nicht gibt (Onboarding-Swipe,
 * Filmabende, Poster-Quiz). Sie werden schon angezeigt, damit man sieht, was kommt, lassen sich aber noch
 * nicht verdienen.
 */
public enum BadgeKey {
    /** Erster Film als gesehen eingetragen. */
    FIRST_MOVIE(BadgeCategory.MOVIES, 1, true),
    /** 10 Filme gesehen. */
    MOVIES_10(BadgeCategory.MOVIES, 10, true),
    /** 50 Filme gesehen. */
    MOVIES_50(BadgeCategory.MOVIES, 50, true),
    /** 100 Filme gesehen. */
    MOVIES_100(BadgeCategory.MOVIES, 100, true),
    /** 500 Filme gesehen. */
    MOVIES_500(BadgeCategory.MOVIES, 500, true),
    /** Gesehene Filme aus sechs verschiedenen Jahrzehnten. */
    SIX_DECADES(BadgeCategory.VARIETY, 6, true),
    /** Gesehene Filme aus zehn verschiedenen Genres. */
    TEN_GENRES(BadgeCategory.VARIETY, 10, true),
    /** Drei Filme an einem Tag gesehen. */
    MARATHON(BadgeCategory.MOMENTS, 3, true),
    /** Alle bereits erschienenen Teile einer Filmreihe gesehen; das Ziel hängt von der Reihe ab. */
    COLLECTION_COMPLETE(BadgeCategory.MOMENTS, 1, true),
    /** Onboarding abgeschlossen; kommt mit dem Onboarding-Swipe. */
    ONBOARDING_DONE(BadgeCategory.MOMENTS, 1, false),
    /** Erster Filmabend; kommt mit den Filmabenden. */
    FIRST_MOVIE_NIGHT(BadgeCategory.SOCIAL, 1, false),
    /** Erster Sieg im Poster-Quiz; kommt mit dem Großbild-Modus. */
    FIRST_QUIZ_WIN(BadgeCategory.SOCIAL, 1, false);

    private final BadgeCategory category;
    private final int goal;
    private final boolean available;

    BadgeKey(BadgeCategory category, int goal, boolean available) {
        this.category = category;
        this.goal = goal;
        this.available = available;
    }

    /**
     * Gruppe in der Anzeige.
     *
     * @return Gruppe
     */
    public BadgeCategory category() {
        return category;
    }

    /**
     * Ziel, z. B. 10 Filme; bei Filmreihen nur der Startwert.
     *
     * @return Ziel ab 1
     */
    public int goal() {
        return goal;
    }

    /**
     * Ob sich das Abzeichen schon verdienen lässt.
     *
     * @return {@code false}, solange die zugehörige Funktion fehlt
     */
    public boolean available() {
        return available;
    }
}
