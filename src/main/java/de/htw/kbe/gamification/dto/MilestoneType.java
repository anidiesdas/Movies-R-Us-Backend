package de.htw.kbe.gamification.dto;

/**
 * Regel eines Meilensteins; zusammen mit dem Zielwert ergibt sie z. B. „100 Filme gesehen“.
 *
 * <p>Regeln mit {@code available = false} hängen an Funktionen, die es noch nicht gibt (Onboarding-Swipe,
 * Filmabende, Poster-Quiz). Ihre Meilensteine werden schon angezeigt, lassen sich aber noch nicht erreichen.
 */
public enum MilestoneType {
    /** Anzahl gesehener Filme. */
    MOVIES_WATCHED(true),
    /** Anzahl gesehener und bewerteter Filme. */
    MOVIES_RATED(true),
    /** Gesehene Filme aus so vielen verschiedenen Jahrzehnten. */
    DECADES_WATCHED(true),
    /** Gesehene Filme aus so vielen verschiedenen Genres. */
    GENRES_WATCHED(true),
    /** So viele Filme an einem Tag gesehen. */
    MOVIES_ON_ONE_DAY(true),
    /** So viele Filmreihen komplett gesehen (alle erschienenen Teile, mindestens zwei). */
    COLLECTIONS_COMPLETED(true),
    /** Level erreicht. */
    LEVEL_REACHED(true),
    /** Onboarding abgeschlossen; kommt mit dem Onboarding-Swipe. */
    ONBOARDING_FINISHED(false),
    /** So vielen Filmabenden beigetreten; kommt mit den Filmabenden. */
    MOVIE_NIGHTS_JOINED(false),
    /** So oft das Poster-Quiz gewonnen; kommt mit dem Großbild-Modus. */
    QUIZZES_WON(false),
    /**
     * Eigene Regel im Code, passend zum Schlüssel des Meilensteins (z. B. {@code HALLOWEEN}). Nur für
     * Meilensteine aus dem Google Sheet; ob sie sich schon erreichen lassen, hängt vom Schlüssel ab.
     */
    SPECIAL(true);

    private final boolean available;

    MilestoneType(boolean available) {
        this.available = available;
    }

    /**
     * Ob sich Meilensteine dieser Regel schon erreichen lassen.
     *
     * @return {@code false} für Funktionen, die noch fehlen
     */
    public boolean available() {
        return available;
    }
}
