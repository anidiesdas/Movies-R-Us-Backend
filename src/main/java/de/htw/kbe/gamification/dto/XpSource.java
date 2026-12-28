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
    /** Meilenstein mit Abzeichen erreicht (außer für Level); Referenz ist sein Schlüssel, z. B. {@code MOVIES_10}. */
    MILESTONE_REACHED
}
