package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Augen und Mund wie bei einer Spielfigur einstellen: jede Einstellung unabhängig in drei Stufen, 1 tiefer, enger
 * oder kleiner, 2 wie gezeichnet, 3 höher, weiter oder größer. Fehlt eine Angabe, gilt Stufe 2.
 *
 * @param eyeHeight   Höhe der Augen
 * @param eyeSpacing  Abstand der Augen
 * @param eyeSize     Größe der Augen
 * @param mouthHeight Höhe des Munds
 * @param mouthSize   Größe des Munds
 */
@Schema(description = "Augen und Mund einstellen, je Stufe 1 bis 3", example = """
        {"eyeHeight": 2, "eyeSpacing": 3, "eyeSize": 2, "mouthHeight": 1, "mouthSize": 2}""")
public record AvatarFace(
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer eyeHeight,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer eyeSpacing,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer eyeSize,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer mouthHeight,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer mouthSize) {

    /** Stufe tiefer, enger oder kleiner. */
    public static final int MIN_STEP = 1;
    /** Stufe höher, weiter oder größer. */
    public static final int MAX_STEP = 3;
    /** Stufe ohne Angabe, so wie Augen und Mund gezeichnet sind. */
    public static final int DEFAULT_STEP = 2;
    private static final String STEP_MESSAGE = "Bitte wähle eine Stufe von 1 bis 3.";

    /**
     * Gleiche Einstellungen, fehlende Angaben auf Stufe 2.
     *
     * @param face Einstellungen, auch {@code null}
     * @return vollständige Einstellungen
     */
    public static AvatarFace complete(AvatarFace face) {
        if (face == null) {
            return new AvatarFace(DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP);
        }
        return new AvatarFace(orDefault(face.eyeHeight()), orDefault(face.eyeSpacing()), orDefault(face.eyeSize()),
                orDefault(face.mouthHeight()), orDefault(face.mouthSize()));
    }

    private static Integer orDefault(Integer step) {
        return step == null ? Integer.valueOf(DEFAULT_STEP) : step;
    }
}
