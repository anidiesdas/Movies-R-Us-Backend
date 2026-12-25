package de.htw.kbe.gamification.dto;

/**
 * Kategorie eines Avatar-Teils. Die Reihenfolge ist die der Ebenen von hinten nach vorne: Das Frontend zeichnet
 * den Hintergrund zuerst und die Status-Bubble zuletzt. Farben sind keine eigenen Kategorien: Jede Farbvariante ist
 * ein eigenes Teil, z. B. {@code body_female_3}.
 */
public enum CosmeticCategory {
    /** Ebene 1: Hintergrund. */
    BACKGROUND(true),
    /** Ebene 2: Partikel oder Aura, z. B. Leuchten; freiwillig. */
    AURA(false),
    /** Ebene 3: Haare hinter dem Kopf, z. B. Pferdeschwanz; freiwillig. */
    HAIR_BACK(false),
    /** Ebene 4: Körper, eine weibliche oder männliche 3D-Figur auf einem Podest, je in mehreren Hautfarben. */
    BODY(true),
    /** Ebene 5: Augen mit Brauen; Höhe, Abstand und Größe stellt man am Avatar ein. */
    FACE(true),
    /** Ebene 6: Mund; Höhe und Größe stellt man am Avatar ein. */
    MOUTH(true),
    /** Ebene 7: Kleidung. */
    OUTFIT(true),
    /** Ebene 8: Gegenstand in der Hand, z. B. ein Popcorn-Eimer; freiwillig. */
    HAND_ITEM(false),
    /** Ebene 9: Haare vor dem Kopf, also die Frisur. */
    HAIR_FRONT(true),
    /** Ebene 10: Gesichts-Accessoire, z. B. eine Brille; freiwillig. */
    FACE_ACCESSORY(false),
    /** Ebene 11: Kopfbedeckung; freiwillig. */
    HEADWEAR(false),
    /** Ebene 12: Begleiter, z. B. eine Katze; freiwillig. */
    PET(false),
    /** Ebene 13: Rahmen um den Avatar; freiwillig. */
    FRAME(false),
    /** Ebene 14: Status-Bubble mit Emoji oder kurzem Text; freiwillig. */
    STATUS(false);

    private final boolean required;

    CosmeticCategory(boolean required) {
        this.required = required;
    }

    /**
     * Ob jeder Avatar ein Teil dieser Kategorie haben muss.
     *
     * @return {@code true} für Hintergrund, Körper, Gesicht, Kleidung und Frisur
     */
    public boolean required() {
        return required;
    }
}
