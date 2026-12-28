package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Namen einer neuen oder geänderten Kategorie; den Schlüssel vergibt das Backend.
 *
 * @param nameDe deutscher Name
 * @param nameEn englischer Name
 */
@Schema(description = "Namen einer Kategorie", example = """
        {"nameDe": "Klassiker", "nameEn": "Classics"}""")
public record BadgeCategoryRequest(
        @NotBlank(message = "Bitte einen deutschen Namen angeben.")
        @Size(max = ManagementRules.NAME_MAX, message = ManagementRules.NAME_MESSAGE)
        String nameDe,
        @NotBlank(message = "Bitte einen englischen Namen angeben.")
        @Size(max = ManagementRules.NAME_MAX, message = ManagementRules.NAME_MESSAGE)
        String nameEn) {
}
