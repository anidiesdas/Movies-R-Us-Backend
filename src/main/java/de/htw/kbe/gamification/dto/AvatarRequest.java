package de.htw.kbe.gamification.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Avatar zusammenstellen: ein Teil je Kategorie, Haut-, Haar- und Augenfarbe, dazu Augen, Nase und Mund
 * einstellen.
 *
 * @param parts     Schlüssel des Cosmetics je Kategorie; Pflicht sind nur die Kategorien mit
 *                  {@link CosmeticCategory#required()}
 * @param skinTone  Hautfarbe, mit der die App Körper, Nase und Hände färbt
 * @param hairColor Haarfarbe, mit der die App Frisur und Augenbrauen färbt
 * @param eyeColor  Augenfarbe, mit der die App die Iris der Augen färbt
 * @param face      Höhe, Abstand und Größe von Augen, Augenbrauen, Nase, Mund und Brille; ohne Angabe alles auf
 *                  Stufe 2
 */
@Schema(description = "Avatar zusammenstellen", example = """
        {"parts": {"BACKGROUND": "background_grid_studio", "BODY": "body_base", "FACE": "eyes_annoyed",
         "EYEBROWS": "brows_soft", "NOSE": "nose_arch", "MOUTH": "mouth_wavy",
         "OUTFIT": "outfit_tshirt_blue_jeans", "SHOES": "shoes_slip_on_checker_black", "HAIR_FRONT": "hair_shaggy"},
         "skinTone": "SKIN_2", "hairColor": "DARK_BROWN", "eyeColor": "DARK_BROWN",
         "face": {"eyeSize": 3, "browSize": 3, "browHeight": 3}}""")
public record AvatarRequest(
        @NotNull(message = "Bitte wähle die Teile deines Avatars.")
        Map<@NotNull CosmeticCategory, @NotBlank(message = "Bitte wähle ein Teil.") String> parts,
        @NotNull(message = "Bitte wähle eine Hautfarbe.") SkinTone skinTone,
        @NotNull(message = "Bitte wähle eine Haarfarbe.") HairColor hairColor,
        @NotNull(message = "Bitte wähle eine Augenfarbe.") EyeColor eyeColor,
        @Valid AvatarFace face) {
}
