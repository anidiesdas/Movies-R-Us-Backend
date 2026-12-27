package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Geänderter Meilenstein; der Schlüssel bleibt. Mit {@code badgeCategory} ist er ein Abzeichen und braucht
 * beide Namen.
 *
 * @param type          Regel
 * @param target        Zielwert
 * @param badgeCategory Schlüssel der Kategorie, wenn er ein Abzeichen ist, sonst {@code null}
 * @param nameDe        deutscher Name oder {@code null}
 * @param nameEn        englischer Name oder {@code null}
 * @param descriptionDe deutsche Voraussetzung oder {@code null}, dann baut das Frontend sie aus der Regel
 * @param descriptionEn englische Voraussetzung oder {@code null}
 * @param enabled       ob er gilt
 */
@Schema(description = "Geänderter Meilenstein", example = """
        {"type": "MOVIES_WATCHED", "target": 25, "badgeCategory": "MOVIES", "nameDe": "25 Filme",
         "nameEn": "25 movies", "enabled": true}""")
public record MilestoneUpdateRequest(
        @NotNull(message = "Bitte eine Regel wählen.")
        MilestoneType type,
        @Min(value = ManagementRules.TARGET_MIN, message = ManagementRules.TARGET_MESSAGE)
        @Max(value = ManagementRules.TARGET_MAX, message = ManagementRules.TARGET_MESSAGE)
        int target,
        String badgeCategory,
        @Size(max = ManagementRules.NAME_MAX, message = ManagementRules.NAME_MESSAGE)
        String nameDe,
        @Size(max = ManagementRules.NAME_MAX, message = ManagementRules.NAME_MESSAGE)
        String nameEn,
        @RequirementText
        String descriptionDe,
        @RequirementText
        String descriptionEn,
        boolean enabled) {
}
