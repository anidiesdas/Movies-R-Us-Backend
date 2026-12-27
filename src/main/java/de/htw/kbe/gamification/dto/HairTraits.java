package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Merkmale einer Frisur, nach denen die Auswahl im Avatar-Editor filtert.
 *
 * @param length  Länge
 * @param texture Struktur; {@code null}, wenn keine passt, z. B. Dreadlocks
 * @param shape   offen oder hochgesteckt
 */
@Schema(description = "Merkmale einer Frisur zum Filtern", example = """
        {"length": "SHORT", "texture": "CURLY", "shape": "OPEN"}""")
public record HairTraits(
        @NotNull(message = "Bitte eine Haarlänge wählen.")
        HairLength length,
        HairTexture texture,
        @NotNull(message = "Bitte wählen, ob die Frisur offen oder hochgesteckt ist.")
        HairShape shape) {
}
