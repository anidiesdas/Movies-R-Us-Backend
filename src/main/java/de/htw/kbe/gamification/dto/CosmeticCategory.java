package de.htw.kbe.gamification.dto;

/**
 * Kategorie eines Avatar-Teils. Die Reihenfolge ist die der Ebenen von hinten nach vorne: Das Frontend zeichnet
 * den Hintergrund zuerst und die Status-Bubble zuletzt. Haut-, Haar- und Augenfarbe stehen am Avatar, nicht als
 * Kategorie; die App färbt die Teile damit.
 */
public enum CosmeticCategory {
    /** Ebene 1: Hintergrund. */
    BACKGROUND(true),
    /** Ebene 2: Partikel oder Aura; derzeit ohne Teile. */
    AURA(false),
    /** Ebene 3: Haare hinter dem Kopf, z. B. Pferdeschwanz; freiwillig. */
    HAIR_BACK(false),
    /** Ebene 4: Körper, eine Figur im 2D-Stil, gefärbt mit der Hautfarbe. */
    BODY(true),
    /** Ebene 5: Nase im Hautton des Körpers, unter den Augen; freiwillig. */
    NOSE(false),
    /** Ebene 6: Augen; Größe, Höhe und Abstand stellt man am Avatar ein. */
    FACE(true),
    /** Ebene 7: Mund; Größe und Höhe stellt man am Avatar ein. */
    MOUTH(true),
    /** Ebene 8: Augenbrauen in der Haarfarbe, mit eigenen Reglern unabhängig von den Augen; freiwillig. */
    EYEBROWS(false),
    /** Ebene 9: Haare vor dem Kopf, also die Frisur; lange Haare fallen hinter die Kleidung; ohne ist eine Glatze. */
    HAIR_FRONT(false),
    /** Ebene 10: Gesichts-Accessoire, z. B. eine Brille; unter der Kleidung; freiwillig. */
    FACE_ACCESSORY(false),
    /** Ebene 11: Kleidung, über der Frisur. */
    OUTFIT(true),
    /** Ebene 12: Gegenstand in der Hand; derzeit ausgeschaltet. */
    HAND_ITEM(false),
    /** Ebene 13: Schuhe, über der Kleidung gezeichnet; freiwillig. */
    SHOES(false),
    /** Ebene 14: Kopfbedeckung; freiwillig. */
    HEADWEAR(false),
    /** Ebene 15: Haustier, z. B. ein Yeti; ganz vorne; freiwillig. */
    PET(false),
    /** Ebene 16: Rahmen um den Avatar; derzeit ohne Teile. */
    FRAME(false),
    /** Ebene 17: Status-Bubble; derzeit ohne Teile. */
    STATUS(false);

    private final boolean required;

    CosmeticCategory(boolean required) {
        this.required = required;
    }

    /**
     * Ob jeder Avatar ein Teil dieser Kategorie haben muss.
     *
     * @return {@code true} für Hintergrund, Körper, Gesicht, Mund und Kleidung
     */
    public boolean required() {
        return required;
    }

    /**
     * Ob die Kategorie zu einem gespeicherten Outfit gehört: Haare, Kleidung, Schuhe und Zubehör. Figur, Gesicht
     * und alles um die Figur herum (Hintergrund, Aura, Haustier, Rahmen, Status) bleiben beim Anziehen, wie sie
     * sind.
     *
     * @return {@code true} für Frisur, Haare hinten, Kleidung, Schuhe, Hand-Item, Gesichts-Accessoire und
     *         Kopfbedeckung
     */
    public boolean wearable() {
        return switch (this) {
            case HAIR_BACK, HAIR_FRONT, OUTFIT, SHOES, HAND_ITEM, FACE_ACCESSORY, HEADWEAR -> true;
            default -> false;
        };
    }
}
