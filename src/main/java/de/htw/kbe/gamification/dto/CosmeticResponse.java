package de.htw.kbe.gamification.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Cosmetic mit Freischaltstatus für die angemeldete Person.
 *
 * @param key        Schlüssel, z. B. {@code hair_popcorn_bun}
 * @param category   Ebene
 * @param rarity     Seltenheit
 * @param unlockType Art der Freischaltung
 * @param milestone  Meilenstein, der das Teil freischaltet; {@code null} auch, wenn er versteckt oder noch
 *                   keiner verbunden ist
 * @param nameDe     deutscher Name
 * @param nameEn     englischer Name
 * @param imageUrl   Pfad zum hochgeladenen Bild oder {@code null}, dann zeichnet das Frontend selbst
 * @param unlocked   ob die Person das Teil benutzen darf
 * @param blocksHairBack ob die Frisur keine Haare hinten zulässt (kurze Frisuren)
 * @param hair       Merkmale zum Filtern, nur bei Frisuren; sonst {@code null}
 * @param placement  Feinjustierung für Stufe 2 der Regler
 */
@Schema(description = "Cosmetic mit Freischaltstatus", example = """
        {"key": "hair_popcorn_bun", "category": "HAIR_FRONT", "rarity": "COMMON", "unlockType": "MILESTONE",
         "milestone": {"key": "LEVEL_5", "type": "LEVEL_REACHED", "target": 5, "nameDe": null, "nameEn": null},
         "nameDe": "Popcorn-Dutt", "nameEn": "Popcorn bun", "imageUrl": null, "unlocked": false,
         "blocksHairBack": false, "hair": {"length": "MEDIUM", "texture": "STRAIGHT", "shape": "UPDO"},
         "placement": {"height": 0, "size": 100, "spacing": 0}}""")
public record CosmeticResponse(String key, CosmeticCategory category, Rarity rarity, UnlockType unlockType,
        MilestoneSummaryResponse milestone, String nameDe, String nameEn, String imageUrl, boolean unlocked,
        boolean blocksHairBack, HairTraits hair, CosmeticPlacement placement) {
}
