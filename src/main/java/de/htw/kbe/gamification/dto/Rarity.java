package de.htw.kbe.gamification.dto;

/**
 * Seltenheit eines Cosmetics.
 */
public enum Rarity {
    /** Häufig, z. B. Starter-Set und Belohnungen auf Feld 5, 15, 25 … */
    COMMON,
    /** Selten, z. B. Belohnungen auf Feld 10, 20, 30 … */
    RARE,
    /** Episch, z. B. Weltwechsel ab Level 50. */
    EPIC,
    /** Legendär, z. B. Level 100. */
    LEGENDARY
}
