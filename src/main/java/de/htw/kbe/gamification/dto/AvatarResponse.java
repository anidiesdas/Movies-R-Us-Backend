package de.htw.kbe.gamification.dto;

import java.time.Instant;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eigener Avatar.
 *
 * @param parts     Schlüssel des Cosmetics je Kategorie
 * @param updatedAt zuletzt geändert
 * @param xpAwarded Erfahrungspunkte, die dieses Speichern gebracht hat; nur beim ersten Avatar mehr als 0
 */
@Schema(description = "Eigener Avatar", example = """
        {"parts": {"BACKGROUND": "background_cinema", "BODY": "body_female_3", "FACE": "face_friendly",
         "OUTFIT": "outfit_sweater_blue_jeans", "HAIR_FRONT": "hair_curly", "FRAME": "frame_simple"},
         "updatedAt": "2026-12-19T15:00:00Z", "xpAwarded": 25}""")
public record AvatarResponse(Map<CosmeticCategory, String> parts, Instant updatedAt, int xpAwarded) {
}
