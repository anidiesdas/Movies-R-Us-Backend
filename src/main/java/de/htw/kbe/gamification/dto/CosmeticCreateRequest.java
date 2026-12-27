package de.htw.kbe.gamification.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Neues Cosmetic. Schlüssel und Ebene bleiben danach fest.
 *
 * @param key          Schlüssel
 * @param category     Ebene
 * @param rarity       Seltenheit
 * @param unlockType   Art der Freischaltung
 * @param milestoneKey Meilenstein bei {@code MILESTONE}; {@code null}, solange keiner verbunden ist
 * @param nameDe       deutscher Name
 * @param nameEn       englischer Name
 * @param enabled      ob das Teil angeboten wird
 * @param blocksHairBack ob die Frisur keine Haare hinten zulässt; zählt nur bei {@code HAIR_FRONT}
 * @param hair         Merkmale zum Filtern; zählt nur bei {@code HAIR_FRONT}, {@code null} entfernt sie
 * @param placement    Feinjustierung für Stufe 2 der Regler (nur Gesicht, Haare, Brille, Kopfbedeckung);
 *                     {@code null} lässt sie, wie sie ist
 */
@Schema(description = "Neues Cosmetic", example = """
        {"key": "headwear_director_cap", "category": "HEADWEAR", "rarity": "RARE", "unlockType": "MILESTONE",
         "milestoneKey": "MOVIES_50", "nameDe": "Regie-Kappe", "nameEn": "Director's cap",
         "enabled": true, "blocksHairBack": false, "hair": null, "placement": null}""")
public record CosmeticCreateRequest(
        @NotBlank(message = ManagementRules.COSMETIC_KEY_MESSAGE)
        @Pattern(regexp = ManagementRules.COSMETIC_KEY_PATTERN, message = ManagementRules.COSMETIC_KEY_MESSAGE)
        String key,
        @NotNull(message = "Bitte eine Ebene wählen.")
        CosmeticCategory category,
        @NotNull(message = "Bitte eine Seltenheit wählen.")
        Rarity rarity,
        @NotNull(message = "Bitte wählen, wie das Teil freigeschaltet wird.")
        UnlockType unlockType,
        String milestoneKey,
        @NotBlank(message = "Bitte einen deutschen Namen angeben.")
        @Size(max = ManagementRules.NAME_MAX, message = ManagementRules.NAME_MESSAGE)
        String nameDe,
        @NotBlank(message = "Bitte einen englischen Namen angeben.")
        @Size(max = ManagementRules.NAME_MAX, message = ManagementRules.NAME_MESSAGE)
        String nameEn,
        boolean enabled,
        boolean blocksHairBack,
        @Valid
        HairTraits hair,
        @Valid
        CosmeticPlacement placement) {
}
