package de.htw.kbe.gamification.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Cosmetic in der Verwaltung, auch wenn es ausgeschaltet ist.
 *
 * @param key          Schlüssel
 * @param category     Ebene
 * @param rarity       Seltenheit
 * @param unlockType   Art der Freischaltung
 * @param milestoneKey Meilenstein bei {@code MILESTONE}; {@code null}, solange keiner verbunden ist
 * @param nameDe       deutscher Name
 * @param nameEn       englischer Name
 * @param enabled      ob das Teil angeboten wird
 * @param sortOrder    Stelle in der Ebene
 * @param imageUrl     Pfad zum hochgeladenen Bild oder {@code null}
 * @param blocksHairBack ob die Frisur keine Haare hinten zulässt (nur bei {@code HAIR_FRONT})
 * @param hair         Merkmale zum Filtern, nur bei {@code HAIR_FRONT}; sonst {@code null}
 * @param placement    Feinjustierung für Stufe 2 der Regler
 */
@Schema(description = "Cosmetic in der Verwaltung", example = """
        {"key": "hair_popcorn_bun", "category": "HAIR_FRONT", "rarity": "COMMON", "unlockType": "MILESTONE",
         "milestoneKey": "LEVEL_5", "nameDe": "Popcorn-Dutt", "nameEn": "Popcorn bun", "enabled": true,
         "sortOrder": 50, "imageUrl": null, "blocksHairBack": false,
         "hair": {"length": "MEDIUM", "texture": "STRAIGHT", "shape": "UPDO"},
         "placement": {"height": 0, "size": 100, "spacing": 0}}""")
public record CosmeticAdminResponse(
        String key,
        CosmeticCategory category,
        Rarity rarity,
        UnlockType unlockType,
        String milestoneKey,
        String nameDe,
        String nameEn,
        boolean enabled,
        int sortOrder,
        String imageUrl,
        boolean blocksHairBack,
        HairTraits hair,
        CosmeticPlacement placement) {
}
