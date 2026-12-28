package de.htw.kbe.gamification.dto;

import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Kategorien der Abzeichen und wie viele versteckte es gibt; welche das sind, bleibt geheim.
 *
 * @param categories  Kategorien in der Reihenfolge der Anzeige, auch leere
 * @param hiddenTotal Anzahl aller eingeschalteten versteckten Abzeichen, auch der schon erreichten
 */
@Schema(description = "Kategorien der Abzeichen und Anzahl der versteckten", example = """
        {"categories": [{"key": "SERIES", "nameDe": "Filmreihen", "nameEn": "Movie series"}], "hiddenTotal": 17}""")
public record BadgeCategoriesResponse(List<BadgeCategoryResponse> categories, int hiddenTotal) {
}
