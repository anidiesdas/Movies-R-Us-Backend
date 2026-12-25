package de.htw.kbe.gamification.dto;

import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Meilenstein in der Verwaltung.
 *
 * @param key           Schlüssel
 * @param type          Regel
 * @param target        Zielwert
 * @param badgeCategory Gruppe, wenn er ein Abzeichen ist, sonst {@code null}
 * @param nameDe        deutscher Name oder {@code null}
 * @param nameEn        englischer Name oder {@code null}
 * @param enabled       ob er gilt
 * @param available     ob sich die Regel schon erreichen lässt
 * @param sortOrder     Stelle in der Anzeige
 * @param reachedBy     wie viele Personen ihn erreicht haben (ohne „Level erreicht“, das nicht gespeichert wird)
 * @param rewards       Schlüssel der Teile, die er freischaltet
 */
@Schema(description = "Meilenstein in der Verwaltung", example = """
        {"key": "MOVIES_10", "type": "MOVIES_WATCHED", "target": 10, "badgeCategory": "MOVIES",
         "nameDe": "10 Filme", "nameEn": "10 movies", "enabled": true, "available": true, "sortOrder": 20,
         "reachedBy": 3, "rewards": ["outfit_usher_vest"]}""")
public record MilestoneAdminResponse(
        String key,
        MilestoneType type,
        int target,
        BadgeCategory badgeCategory,
        String nameDe,
        String nameEn,
        boolean enabled,
        boolean available,
        int sortOrder,
        long reachedBy,
        List<String> rewards) {
}
