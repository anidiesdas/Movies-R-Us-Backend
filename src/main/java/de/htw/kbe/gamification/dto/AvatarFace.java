package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Augen, Augenbrauen, Nase, Mund und Brille wie bei einer Spielfigur einstellen: jede Einstellung unabhängig in drei
 * Stufen, 1 kleiner, tiefer oder enger, 2 wie gezeichnet, 3 größer, höher oder weiter. Fehlt eine Angabe, gilt
 * Stufe 2.
 *
 * @param eyeHeight   Höhe der Augen
 * @param eyeSpacing  Abstand der Augen
 * @param eyeSize     Größe der Augen
 * @param browHeight  Höhe der Augenbrauen, unabhängig von der Höhe der Augen
 * @param browSpacing Abstand der Augenbrauen, unabhängig vom Abstand der Augen
 * @param browSize    Größe der Augenbrauen
 * @param noseHeight  Höhe der Nase
 * @param noseSize    Größe der Nase
 * @param mouthHeight Höhe des Munds
 * @param mouthSize   Größe des Munds
 * @param glassesHeight Höhe der Brille
 * @param glassesSize Größe der Brille
 */
@Schema(description = "Augen, Augenbrauen, Nase, Mund und Brille einstellen, je Stufe 1 bis 3", example = """
        {"eyeHeight": 2, "eyeSpacing": 3, "eyeSize": 2, "browHeight": 2, "browSpacing": 2,
         "browSize": 2, "noseHeight": 2, "noseSize": 1, "mouthHeight": 1,
         "mouthSize": 2, "glassesHeight": 2, "glassesSize": 3}""")
public record AvatarFace(
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer eyeHeight,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer eyeSpacing,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer eyeSize,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer browHeight,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer browSpacing,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer browSize,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer noseHeight,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer noseSize,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer mouthHeight,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer mouthSize,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer glassesHeight,
        @Min(value = MIN_STEP, message = STEP_MESSAGE) @Max(value = MAX_STEP, message = STEP_MESSAGE)
        Integer glassesSize) {

    /** Stufe kleiner, tiefer oder enger. */
    public static final int MIN_STEP = 1;
    /** Stufe größer, höher oder weiter. */
    public static final int MAX_STEP = 3;
    /** Stufe ohne Angabe, so wie Augen, Nase und Mund gezeichnet sind. */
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
            return new AvatarFace(DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP,
                    DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP, DEFAULT_STEP);
        }
        return new AvatarFace(orDefault(face.eyeHeight()), orDefault(face.eyeSpacing()), orDefault(face.eyeSize()),
                orDefault(face.browHeight()), orDefault(face.browSpacing()), orDefault(face.browSize()),
                orDefault(face.noseHeight()), orDefault(face.noseSize()), orDefault(face.mouthHeight()),
                orDefault(face.mouthSize()), orDefault(face.glassesHeight()), orDefault(face.glassesSize()));
    }

    private static Integer orDefault(Integer step) {
        return step == null ? Integer.valueOf(DEFAULT_STEP) : step;
    }
}
