package de.htw.kbe.gamification.dto;

/**
 * Kategorie eines Avatar-Teils. Jede Kategorie außer {@link #ACCESSORY} braucht ein Teil.
 */
public enum CosmeticCategory {
    /** Grundform des Kopfes. */
    BASE,
    /** Hautton. */
    SKIN_TONE,
    /** Frisur. */
    HAIR,
    /** Kleidung. */
    OUTFIT,
    /** Zubehör, z. B. eine 3D-Brille; freiwillig. */
    ACCESSORY,
    /** Hintergrund. */
    BACKGROUND,
    /** Rahmen um den Avatar. */
    FRAME;

    /**
     * Ob jeder Avatar ein Teil dieser Kategorie haben muss.
     *
     * @return {@code true} für alle Kategorien außer Zubehör
     */
    public boolean required() {
        return this != ACCESSORY;
    }
}
