package de.htw.kbe.gamification.dto;

/**
 * Wie ein Cosmetic freigeschaltet wird.
 */
public enum UnlockType {
    /** Gehört zum Starter-Set und ist immer frei. */
    STARTER,
    /** Mit einem Meilenstein frei, z. B. „Level 5 erreicht“; gesperrt, solange keiner verbunden ist. */
    MILESTONE,
    /** Mit einer geschafften Challenge frei. */
    CHALLENGE
}
