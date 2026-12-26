package de.htw.kbe.gamification.dto;

import java.time.Instant;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Gespeichertes Outfit.
 *
 * @param id        ID
 * @param name      Name
 * @param parts     Schlüssel des Cosmetics je Kategorie
 * @param hairColor Haarfarbe für Frisur, Haare hinten und Augenbrauen
 * @param createdAt gespeichert am
 */
@Schema(description = "Gespeichertes Outfit", example = """
        {"id": 7, "name": "Kinoabend", "parts": {"HAIR_FRONT": "hair_medium", "HAIR_BACK": "hair_back_long",
         "OUTFIT": "outfit_dress_red", "SHOES": "shoes_high_top_red"}, "hairColor": "CHESTNUT",
         "createdAt": "2026-12-26T18:00:00Z"}""")
public record AvatarLookResponse(long id, String name, Map<CosmeticCategory, String> parts, HairColor hairColor,
        Instant createdAt) {
}
