package de.htw.kbe.gamification.dto;

import java.time.Instant;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eigener Avatar.
 *
 * @param id        ID des Avatars
 * @param active    ob der Avatar das Profilbild ist; genau einer der eigenen Avatare ist aktiv
 * @param parts     Schlüssel des Cosmetics je Kategorie
 * @param skinTone  Hautfarbe für Körper, Nase und Hände
 * @param hairColor Haarfarbe für Frisur und Augenbrauen
 * @param eyeColor  Augenfarbe für die Iris der Augen
 * @param face      Höhe, Abstand und Größe von Augen, Augenbrauen, Nase, Mund und Brille, immer vollständig
 * @param updatedAt zuletzt geändert
 * @param xpAwarded Erfahrungspunkte, die dieses Speichern gebracht hat; nur beim ersten Avatar mehr als 0
 */
@Schema(description = "Eigener Avatar", example = """
        {"id": 7, "active": true,
         "parts": {"BACKGROUND": "background_grid_studio", "BODY": "body_base", "FACE": "eyes_annoyed",
         "EYEBROWS": "brows_soft", "NOSE": "nose_arch", "MOUTH": "mouth_wavy",
         "OUTFIT": "outfit_tshirt_blue_jeans", "SHOES": "shoes_slip_on_checker_black", "HAIR_FRONT": "hair_shaggy"},
         "skinTone": "SKIN_2", "hairColor": "DARK_BROWN", "eyeColor": "DARK_BROWN",
         "face": {"eyeSize": 3, "browSize": 3, "browHeight": 3},
         "updatedAt": "2026-12-19T15:00:00Z", "xpAwarded": 25}""")
public record AvatarResponse(long id, boolean active, Map<CosmeticCategory, String> parts, SkinTone skinTone,
        HairColor hairColor, EyeColor eyeColor, AvatarFace face, Instant updatedAt, int xpAwarded) {
}
