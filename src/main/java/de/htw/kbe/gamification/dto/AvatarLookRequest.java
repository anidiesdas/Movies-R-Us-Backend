package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Outfit speichern: Haare, Kleidung, Schuhe und Zubehör mit Haarfarbe unter einem Namen.
 *
 * @param name      Name, 1 bis 30 Zeichen
 * @param parts     Schlüssel des Cosmetics je Kategorie; nur Kategorien mit {@link CosmeticCategory#wearable()},
 *                  Frisur und Kleidung sind Pflicht
 * @param hairColor Haarfarbe für Frisur, Haare hinten und Augenbrauen
 */
@Schema(description = "Outfit speichern", example = """
        {"name": "Kinoabend", "parts": {"HAIR_FRONT": "hair_medium", "HAIR_BACK": "hair_back_long",
         "OUTFIT": "outfit_dress_red", "SHOES": "shoes_high_top_red"}, "hairColor": "CHESTNUT"}""")
public record AvatarLookRequest(
        @NotBlank(message = "Bitte gib dem Outfit einen Namen.")
        @Size(max = 30, message = "Der Name darf höchstens 30 Zeichen lang sein.") String name,
        @NotNull(message = "Bitte wähle die Teile des Outfits.")
        Map<@NotNull CosmeticCategory, @NotBlank(message = "Bitte wähle ein Teil.") String> parts,
        @NotNull(message = "Bitte wähle eine Haarfarbe.") HairColor hairColor) {
}
