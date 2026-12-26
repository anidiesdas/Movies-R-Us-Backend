package de.htw.kbe.discovery.dto;

import java.time.Instant;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eigenes Geschmacksprofil. Jede Liste ist nach Gewicht sortiert, das stärkste „mag“ zuerst und das stärkste
 * „mag nicht“ zuletzt.
 *
 * @param updatedAt Zeitpunkt der Berechnung
 * @param basedOn   woraus das Profil berechnet ist
 * @param genres    Genres
 * @param decades   Jahrzehnte
 * @param keywords  Stichwörter
 * @param directors Regie
 * @param actors    Hauptrollen
 */
@Schema(description = "Eigenes Geschmacksprofil, nur für die Person selbst", example = """
        {"updatedAt": "2026-12-26T18:00:00Z", "basedOn": {"rated": 12, "unrated": 3, "watchlist": 5, "dropped": 1},
         "genres": [{"key": "878", "name": "Science Fiction", "weight": 2.4, "affinity": 1.0},
                    {"key": "27", "name": "Horror", "weight": -0.8, "affinity": -0.33}],
         "decades": [{"key": "2010", "name": "2010", "weight": 3.1, "affinity": 1.0}],
         "keywords": [{"key": "9882", "name": "space", "weight": 1.2, "affinity": 1.0}],
         "directors": [{"key": "525", "name": "Christopher Nolan", "weight": 1.8, "affinity": 1.0}],
         "actors": [{"key": "10297", "name": "Matthew McConaughey", "weight": 1.1, "affinity": 1.0}]}""")
public record TasteProfileResponse(
        Instant updatedAt,
        Basis basedOn,
        List<TasteItem> genres,
        List<TasteItem> decades,
        List<TasteItem> keywords,
        List<TasteItem> directors,
        List<TasteItem> actors) {

    /**
     * Anzahl der Einträge, aus denen das Profil berechnet ist.
     *
     * @param rated     gesehen und bewertet
     * @param unrated   gesehen, aber nicht bewertet
     * @param watchlist auf der Watchlist
     * @param dropped   abgebrochen
     */
    public record Basis(int rated, int unrated, int watchlist, int dropped) {

        /**
         * Ob das Profil auf mindestens einem Eintrag beruht.
         *
         * @return {@code false} ohne Einträge
         */
        public boolean any() {
            return rated + unrated + watchlist + dropped > 0;
        }
    }
}
