package de.htw.kbe.gamification.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Kategorie in der Verwaltung.
 *
 * @param key        Schlüssel, bleibt fest
 * @param nameDe     deutscher Name; mit ihm ordnet das Google Sheet Meilensteine zu
 * @param nameEn     englischer Name
 * @param sortOrder  Stelle in der Anzeige
 * @param milestones Anzahl der Meilensteine darin, auch ausgeschalteter; nur leere lassen sich löschen
 */
@Schema(description = "Kategorie in der Verwaltung", example = """
        {"key": "SERIES", "nameDe": "Filmreihen", "nameEn": "Movie series", "sortOrder": 50, "milestones": 12}""")
public record BadgeCategoryAdminResponse(String key, String nameDe, String nameEn, int sortOrder, long milestones) {
}
