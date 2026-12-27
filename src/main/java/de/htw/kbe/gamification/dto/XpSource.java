package de.htw.kbe.gamification.dto;

/**
 * Wofür es Erfahrungspunkte gibt. Zusammen mit der Referenz (z. B. der ID eines Eintrags) zählt jede
 * Quelle nur einmal.
 */
public enum XpSource {
    /** Film als gesehen eingetragen; Referenz ist die ID des Eintrags. */
    ENTRY_WATCHED,
    /** Film zum ersten Mal bewertet; Referenz ist die ID des Eintrags. */
    ENTRY_RATED,
    /** Film erneut gesehen; Referenz ist die ID des Eintrags und die Nummer des erneuten Sehens, z. B. {@code 12:2}. */
    ENTRY_REWATCHED,
    /** Ersten Avatar gespeichert (Onboarding); Referenz ist immer {@code avatar}. */
    AVATAR_CREATED,
    /** Nur noch alte Gutschriften: Abzeichen bringen keine Punkte mehr. Referenz ist der Schlüssel des Abzeichens. */
    BADGE_EARNED
}
