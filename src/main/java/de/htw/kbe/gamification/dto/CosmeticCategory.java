package de.htw.kbe.gamification.dto;

/**
 * Kategorie eines Avatar-Teils. Die Reihenfolge ist die der Ebenen von hinten nach vorne: Das Frontend zeichnet
 * den Hintergrund zuerst und die Status-Bubble zuletzt. Haut-, Haar- und Augenfarbe stehen am Avatar, nicht als
 * Kategorie; die App färbt die Teile damit.
 */
public enum CosmeticCategory {
    /** Ebene 1: Hintergrund. */
    BACKGROUND(true),
    /** Ebene 2: Partikel oder Aura, z. B. Leuchten; freiwillig. */
    AURA(false),
    /** Ebene 3: Haare hinter dem Kopf, z. B. Pferdeschwanz; freiwillig. */
    HAIR_BACK(false),
    /** Ebene 4: Körper, eine Figur im 2D-Stil, gefärbt mit der Hautfarbe. */
    BODY(true),
    /** Ebene 5: Augen; Größe, Höhe und Abstand stellt man am Avatar ein. */
    FACE(true),
    /** Ebene 6: Augenbrauen in der Haarfarbe; sie folgen Höhe und Abstand der Augen; freiwillig. */
    EYEBROWS(false),
    /** Ebene 7: Nase im Hautton des Körpers; freiwillig. */
    NOSE(false),
    /** Ebene 8: Mund; Größe und Höhe stellt man am Avatar ein. */
    MOUTH(true),
    /** Ebene 9: Schuhe, unter der Kleidung gezeichnet, damit die Hose darüber fällt; freiwillig. */
    SHOES(false),
    /** Ebene 10: Haare vor dem Kopf, also die Frisur; lange Haare fallen hinter die Kleidung. */
    HAIR_FRONT(true),
    /** Ebene 11: Kleidung, über der Frisur. */
    OUTFIT(true),
    /** Ebene 12: Gegenstand in der Hand, z. B. ein Popcorn-Eimer; freiwillig. */
    HAND_ITEM(false),
    /** Ebene 13: Gesichts-Accessoire, z. B. eine Brille; freiwillig. */
    FACE_ACCESSORY(false),
    /** Ebene 14: Kopfbedeckung; freiwillig. */
    HEADWEAR(false),
    /** Ebene 15: Begleiter, z. B. eine Katze; freiwillig. */
    PET(false),
    /** Ebene 16: Rahmen um den Avatar; freiwillig. */
    FRAME(false),
    /** Ebene 17: Status-Bubble mit Emoji oder kurzem Text; freiwillig. */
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
