package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Neuer Meilenstein. Mit {@code badgeCategory} wird er ein Abzeichen und braucht dann beide Namen.
 *
 * @param key           Schlüssel, bleibt danach fest
 * @param type          Regel
 * @param target        Zielwert
 * @param badgeCategory Schlüssel der Kategorie, wenn er ein Abzeichen ist, sonst {@code null}
 * @param nameDe        deutscher Name oder {@code null}
 * @param nameEn        englischer Name oder {@code null}
 * @param descriptionDe deutsche Voraussetzung oder {@code null}, dann baut das Frontend sie aus der Regel
 * @param descriptionEn englische Voraussetzung oder {@code null}
 * @param enabled       ob er gilt
 */
@Schema(description = "Neuer Meilenstein", example = """
        {"key": "MOVIES_250", "type": "MOVIES_WATCHED", "target": 250, "badgeCategory": "MOVIES",
         "nameDe": "250 Filme", "nameEn": "250 movies", "enabled": true}""")
public record MilestoneCreateRequest(
        @NotBlank(message = ManagementRules.MILESTONE_KEY_MESSAGE)
        @Pattern(regexp = ManagementRules.MILESTONE_KEY_PATTERN, message = ManagementRules.MILESTONE_KEY_MESSAGE)
        String key,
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
