package de.htw.kbe.gamification.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eigener Fortschritt: Erfahrungspunkte, Level und Platz auf dem Spielfeld.
 *
 * @param xp            Erfahrungspunkte insgesamt
 * @param level         aktuelles Level, zugleich das Feld auf dem Spielfeld
 * @param maxLevel      höchstes Level
 * @param levelXp       XP, ab denen das aktuelle Level gilt
 * @param nextLevelXp   XP für das nächste Level, oder {@code null} beim höchsten Level
 * @param world         Welt des aktuellen Levels
 * @param worldName     deutscher Name der Welt
 * @param worldNumber   Nummer der Welt, beginnt bei 1
 * @param fieldInWorld  Feld innerhalb der Welt, 1 bis 10
 */
@Schema(description = "Erfahrungspunkte, Level und Spielfeld", example = """
        {"xp": 1240, "level": 5, "maxLevel": 100, "levelXp": 1000, "nextLevelXp": 1500,
         "world": "CINEMA_HALL", "worldName": "Kinosaal", "worldNumber": 1, "fieldInWorld": 5}""")
public record ProgressResponse(
        long xp,
        int level,
        int maxLevel,
        long levelXp,
        Long nextLevelXp,
        World world,
        String worldName,
        int worldNumber,
        int fieldInWorld) {
}
