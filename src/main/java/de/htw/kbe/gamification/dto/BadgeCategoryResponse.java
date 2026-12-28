package de.htw.kbe.gamification.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Kategorie der Abzeichen.
 *
 * @param key    Schlüssel, steht bei jedem Abzeichen in {@code category}
 * @param nameDe deutscher Name
 * @param nameEn englischer Name
 */
@Schema(description = "Kategorie der Abzeichen", example = """
        {"key": "SERIES", "nameDe": "Filmreihen", "nameEn": "Movie series"}""")
public record BadgeCategoryResponse(String key, String nameDe, String nameEn) {
}
