package de.htw.kbe.gamification.dto;

import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Meilenstein in der Verwaltung.
 *
 * @param key           Schlüssel
 * @param type          Regel
 * @param target        Zielwert
 * @param badgeCategory Schlüssel der Kategorie, wenn er ein Abzeichen ist, sonst {@code null}
 * @param nameDe        deutscher Name oder {@code null}
 * @param nameEn        englischer Name oder {@code null}
 * @param enabled       ob er gilt
 * @param available     ob sich die Regel schon erreichen lässt
 * @param sortOrder     Stelle in der Anzeige
 * @param reachedBy     wie viele Personen ihn erreicht haben (ohne „Level erreicht“, das nicht gespeichert wird)
 * @param rewards       Schlüssel der Teile, die er freischaltet
 * @param hidden        ob er versteckt ist, bis man ihn erreicht hat
 * @param descriptionDe Voraussetzung; {@code null}, wenn das Frontend sie aus Regel und Ziel baut
 * @param descriptionEn englische Voraussetzung oder {@code null}
 * @param imageUrl      Pfad zum hochgeladenen Icon oder {@code null}, wenn das Frontend sein eigenes zeigt
 * @param fromSheet     ob er im Google Sheet steht; dann sind Regel und Zielwert fest
 */
@Schema(description = "Meilenstein in der Verwaltung", example = """
        {"key": "MOVIES_10", "type": "MOVIES_WATCHED", "target": 10, "badgeCategory": "MOVIES",
         "nameDe": "10 Filme", "nameEn": "10 movies", "enabled": true, "available": true, "sortOrder": 20,
         "reachedBy": 3, "rewards": ["outfit_usher_vest"], "hidden": false,
         "descriptionDe": "10 Filme gesehen", "descriptionEn": "10 movies watched",
         "imageUrl": null, "fromSheet": true}""")
public record MilestoneAdminResponse(
        String key,
        MilestoneType type,
        int target,
        String badgeCategory,
        String nameDe,
        String nameEn,
        boolean enabled,
        boolean available,
        int sortOrder,
        long reachedBy,
        List<String> rewards,
        boolean hidden,
        String descriptionDe,
        String descriptionEn,
        String imageUrl,
        boolean fromSheet) {
}
