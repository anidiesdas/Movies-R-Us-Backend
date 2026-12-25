package de.htw.kbe.gamification.dto;

import java.time.Instant;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eigener Avatar.
 *
 * @param parts     Schlüssel des Cosmetics je Kategorie
 * @param face      Höhe, Abstand und Größe von Augen und Mund, immer vollständig
 * @param updatedAt zuletzt geändert
 * @param xpAwarded Erfahrungspunkte, die dieses Speichern gebracht hat; nur beim ersten Avatar mehr als 0
 */
@Schema(description = "Eigener Avatar", example = """
        {"parts": {"BACKGROUND": "background_studio_cream", "BODY": "body_3", "FACE": "eyes_dot",
         "MOUTH": "mouth_smile", "OUTFIT": "outfit_sweater_blue_jeans", "HAIR_FRONT": "hair_wavy_brown",
         "FRAME": "frame_simple"},
         "face": {"eyeHeight": 2, "eyeSpacing": 3, "eyeSize": 2, "mouthHeight": 1, "mouthSize": 2},
         "updatedAt": "2026-12-19T15:00:00Z", "xpAwarded": 25}""")
public record AvatarResponse(Map<CosmeticCategory, String> parts, AvatarFace face, Instant updatedAt,
        int xpAwarded) {
}
