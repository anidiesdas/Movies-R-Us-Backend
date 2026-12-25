package de.htw.kbe.gamification.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Cosmetic mit Freischaltstatus für die angemeldete Person.
 *
 * @param key         Schlüssel, z. B. {@code hair_popcorn_bun}
 * @param category    Kategorie
 * @param rarity      Seltenheit
 * @param unlockType  Art der Freischaltung
 * @param unlockValue Wert der Freischaltung, z. B. das Level; sonst {@code null}
 * @param unlockBadge Abzeichen, das das Teil freischaltet; sonst {@code null}
 * @param unlocked    ob die Person das Teil benutzen darf
 */
@Schema(description = "Cosmetic mit Freischaltstatus", example = """
        {"key": "hair_popcorn_bun", "category": "HAIR_FRONT", "rarity": "COMMON", "unlockType": "LEVEL",
         "unlockValue": 5, "unlockBadge": null, "unlocked": false}""")
public record CosmeticResponse(String key, CosmeticCategory category, Rarity rarity, UnlockType unlockType,
        Integer unlockValue, BadgeKey unlockBadge, boolean unlocked) {
}
