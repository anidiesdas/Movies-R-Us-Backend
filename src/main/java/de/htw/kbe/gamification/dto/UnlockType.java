package de.htw.kbe.gamification.dto;

/**
 * Wie ein Cosmetic freigeschaltet wird.
 */
public enum UnlockType {
    /** Gehört zum Starter-Set und ist immer frei. */
    STARTER,
    /** Ab einem Level frei; der Wert ist das Level. */
    LEVEL,
    /** Mit einem Abzeichen frei. */
    BADGE,
    /** Mit einer geschafften Challenge frei. */
    CHALLENGE
}
