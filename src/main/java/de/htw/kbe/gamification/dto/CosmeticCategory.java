package de.htw.kbe.gamification.dto;

/**
 * Kategorie eines Avatar-Teils. Die Reihenfolge ist die der Ebenen von hinten nach vorne: Das Frontend zeichnet
 * den Hintergrund zuerst und die Status-Bubble zuletzt. Farben sind keine eigenen Kategorien: Jede Farbvariante ist
 * ein eigenes Teil, z. B. {@code body_3}.
 */
public enum CosmeticCategory {
    /** Ebene 1: Hintergrund. */
    BACKGROUND(true),
    /** Ebene 2: Partikel oder Aura, z. B. Leuchten; freiwillig. */
    AURA(false),
    /** Ebene 3: Haare hinter dem Kopf, z. B. Pferdeschwanz; freiwillig. */
    HAIR_BACK(false),
    /** Ebene 4: Körper, eine 3D-Figur auf einem Podest in mehreren Hautfarben. */
    BODY(true),
    /** Ebene 5: Augen mit Brauen; Größe, Höhe und Abstand stellt man am Avatar ein. */
    FACE(true),
    /** Ebene 6: Nase im Hautton des Körpers; freiwillig. */
    NOSE(false),
    /** Ebene 7: Mund; Größe und Höhe stellt man am Avatar ein. */
    MOUTH(true),
    /** Ebene 8: Schuhe, unter der Kleidung gezeichnet, damit die Hose darüber fällt; freiwillig. */
    SHOES(false),
    /** Ebene 9: Kleidung. */
    OUTFIT(true),
    /** Ebene 10: Gegenstand in der Hand, z. B. ein Popcorn-Eimer; freiwillig. */
    HAND_ITEM(false),
    /** Ebene 11: Haare vor dem Kopf, also die Frisur. */
    HAIR_FRONT(true),
    /** Ebene 12: Gesichts-Accessoire, z. B. eine Brille; freiwillig. */
    FACE_ACCESSORY(false),
    /** Ebene 13: Kopfbedeckung; freiwillig. */
    HEADWEAR(false),
    /** Ebene 14: Begleiter, z. B. eine Katze; freiwillig. */
    PET(false),
    /** Ebene 15: Rahmen um den Avatar; freiwillig. */
    FRAME(false),
    /** Ebene 16: Status-Bubble mit Emoji oder kurzem Text; freiwillig. */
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
