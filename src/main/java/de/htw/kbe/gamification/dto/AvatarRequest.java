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
 * @param skinTone  Hautfarbe, mit der die App Körper und Nase färbt
 * @param hairColor Haarfarbe, mit der die App Frisur und Haare hinten färbt
 * @param eyeColor  Augenfarbe, mit der die App die Iris der Augen färbt
 * @param face      Höhe, Abstand und Größe von Augen, Nase und Mund; ohne Angabe alles auf Stufe 2
 */
@Schema(description = "Avatar zusammenstellen", example = """
        {"parts": {"BACKGROUND": "background_cinema", "BODY": "body_base", "FACE": "eyes_wide",
         "MOUTH": "mouth_smile", "OUTFIT": "outfit_sweater_blue_jeans", "HAIR_FRONT": "hair_parted",
         "HAIR_BACK": "hair_back_long", "FRAME": "frame_simple"},
         "skinTone": "SKIN_3", "hairColor": "CHESTNUT", "eyeColor": "LIGHT_BLUE",
         "face": {"eyeHeight": 2, "eyeSpacing": 3, "eyeSize": 2, "mouthHeight": 1, "mouthSize": 2}}""")
public record AvatarRequest(
        @NotNull(message = "Bitte wähle die Teile deines Avatars.")
        Map<@NotNull CosmeticCategory, @NotBlank(message = "Bitte wähle ein Teil.") String> parts,
        @NotNull(message = "Bitte wähle eine Hautfarbe.") SkinTone skinTone,
        @NotNull(message = "Bitte wähle eine Haarfarbe.") HairColor hairColor,
        @NotNull(message = "Bitte wähle eine Augenfarbe.") EyeColor eyeColor,
        @Valid AvatarFace face) {
}
