package de.htw.kbe.gamification.dto;

import java.time.Instant;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eigener Avatar.
 *
 * @param parts     Schlüssel des Cosmetics je Kategorie
 * @param skinTone  Hautfarbe für Körper und Nase
 * @param hairColor Haarfarbe für Frisur und Haare hinten
 * @param eyeColor  Augenfarbe für die Iris der Augen
 * @param face      Höhe, Abstand und Größe von Augen, Nase und Mund, immer vollständig
 * @param updatedAt zuletzt geändert
 * @param xpAwarded Erfahrungspunkte, die dieses Speichern gebracht hat; nur beim ersten Avatar mehr als 0
 */
@Schema(description = "Eigener Avatar", example = """
        {"parts": {"BACKGROUND": "background_cinema", "BODY": "body_base", "FACE": "eyes_wide",
         "MOUTH": "mouth_smile", "OUTFIT": "outfit_sweater_blue_jeans", "HAIR_FRONT": "hair_medium",
         "HAIR_BACK": "hair_back_long", "FRAME": "frame_simple"},
         "skinTone": "SKIN_3", "hairColor": "CHESTNUT", "eyeColor": "LIGHT_BLUE",
         "face": {"eyeHeight": 2, "eyeSpacing": 3, "eyeSize": 2, "mouthHeight": 1, "mouthSize": 2},
         "updatedAt": "2026-12-19T15:00:00Z", "xpAwarded": 25}""")
public record AvatarResponse(Map<CosmeticCategory, String> parts, SkinTone skinTone, HairColor hairColor,
        EyeColor eyeColor, AvatarFace face, Instant updatedAt, int xpAwarded) {
}
