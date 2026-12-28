package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Feinjustierung eines Teils im Gesicht für Stufe 2 der Regler, einer Frisur oder einer Kopfbedeckung, in Bildpunkten
 * der Zeichenfläche (432 × 576). Die Stufen 1 und 3 liegen immer einen festen Schritt darunter und darüber, sie wandern
 * also mit.
 *
 * @param height  Verschiebung nach oben (positiv) oder unten (negativ)
 * @param size    Größe in Prozent, 100 = wie gezeichnet
 * @param spacing Abstand der beiden Hälften weiter (positiv) oder enger (negativ); nur Augen und Augenbrauen
 */
@Schema(description = "Feinjustierung im Gesicht für die Standardstufe, einer Frisur oder Kopfbedeckung", example = """
        {"height": 4, "size": 90, "spacing": -2}""")
public record CosmeticPlacement(
        @NotNull(message = HEIGHT_MESSAGE)
        @Min(value = -MAX_SHIFT, message = HEIGHT_MESSAGE) @Max(value = MAX_SHIFT, message = HEIGHT_MESSAGE)
        Integer height,
        @NotNull(message = SIZE_MESSAGE)
        @Min(value = MIN_SIZE, message = SIZE_MESSAGE) @Max(value = MAX_SIZE, message = SIZE_MESSAGE)
        Integer size,
        @NotNull(message = SPACING_MESSAGE)
        @Min(value = -MAX_SHIFT, message = SPACING_MESSAGE) @Max(value = MAX_SHIFT, message = SPACING_MESSAGE)
        Integer spacing) {
    /** Größte Verschiebung nach oben, unten, außen oder innen. */
    public static final int MAX_SHIFT = 60;
    /** Kleinste Größe in Prozent. */
    public static final int MIN_SIZE = 40;
    /** Größte Größe in Prozent. */
    public static final int MAX_SIZE = 200;
    /** Wie gezeichnet. */
    public static final CosmeticPlacement AS_DRAWN = new CosmeticPlacement(0, 100, 0);
    /** Ebenen, die sich feinjustieren lassen: Gesicht und Brille mit Reglern, Haare und Kopfbedeckungen ohne. */
    public static final Set<CosmeticCategory> ADJUSTABLE = Set.of(CosmeticCategory.FACE, CosmeticCategory.EYEBROWS,
            CosmeticCategory.NOSE, CosmeticCategory.MOUTH, CosmeticCategory.FACE_ACCESSORY,
            CosmeticCategory.HAIR_FRONT, CosmeticCategory.HAIR_BACK, CosmeticCategory.HEADWEAR);
    /** Ebenen in zwei Hälften, nur bei ihnen zählt der Abstand. */
    public static final Set<CosmeticCategory> WITH_SPACING = Set.of(CosmeticCategory.FACE,
            CosmeticCategory.EYEBROWS);
    private static final String HEIGHT_MESSAGE = "Die Höhe muss zwischen -60 und 60 liegen.";
    private static final String SIZE_MESSAGE = "Die Größe muss zwischen 40 und 200 Prozent liegen.";
    private static final String SPACING_MESSAGE = "Der Abstand muss zwischen -60 und 60 liegen.";
}
