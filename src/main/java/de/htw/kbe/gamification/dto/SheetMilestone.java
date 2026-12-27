package de.htw.kbe.gamification.dto;

/**
 * Ein Meilenstein aus dem Google Sheet des Teams, verbunden mit seiner Regel im Code.
 *
 * @param key           Schlüssel
 * @param titleDe       Titel aus dem Sheet
 * @param titleEn       englischer Titel
 * @param requirementDe Voraussetzung aus dem Sheet
 * @param requirementEn englische Voraussetzung
 * @param hidden        ob er bis zum Freischalten versteckt ist
 * @param type          Regel
 * @param target        Zielwert
 * @param category      deutscher Name der Kategorie aus dem Sheet oder leer
 */
public record SheetMilestone(
        String key,
        String titleDe,
        String titleEn,
        String requirementDe,
        String requirementEn,
        boolean hidden,
        MilestoneType type,
        int target,
        String category) {
}
