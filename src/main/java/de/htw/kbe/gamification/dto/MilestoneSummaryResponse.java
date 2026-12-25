package de.htw.kbe.gamification.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Kurzform eines Meilensteins, z. B. für gesperrte Teile („Schalte „Erster Film – 1 Film gesehen“ frei“). Die
 * Voraussetzung baut das Frontend aus Regel und Zielwert, den Titel aus dem Namen; Namen haben nur Abzeichen.
 *
 * @param key    Schlüssel
 * @param type   Regel
 * @param target Zielwert
 * @param nameDe deutscher Name des Abzeichens oder {@code null}
 * @param nameEn englischer Name des Abzeichens oder {@code null}
 * @param descriptionDe Voraussetzung aus dem Google Sheet oder {@code null}
 * @param descriptionEn englische Voraussetzung oder {@code null}
 */
@Schema(description = "Meilenstein in Kurzform", example = """
        {"key": "MOVIES_10", "type": "MOVIES_WATCHED", "target": 10, "nameDe": "10 Filme", "nameEn": "10 movies",
         "descriptionDe": null, "descriptionEn": null}""")
public record MilestoneSummaryResponse(String key, MilestoneType type, int target, String nameDe, String nameEn,
        String descriptionDe, String descriptionEn) {
}
