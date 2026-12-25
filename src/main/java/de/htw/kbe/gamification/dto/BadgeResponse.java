package de.htw.kbe.gamification.dto;

import java.time.Instant;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Abzeichen mit Fortschritt. Namen und Beschreibungen stehen im Frontend (Deutsch und Englisch).
 *
 * @param key       Schlüssel
 * @param category  Gruppe in der Anzeige
 * @param earned    ob die Person es hat
 * @param earnedAt  wann sie es bekommen hat, sonst {@code null}
 * @param progress  bisheriger Stand, höchstens {@code goal}
 * @param goal      Ziel
 * @param detail    Zusatz, bei Filmreihen der Name der Reihe, die am weitesten ist; sonst {@code null}
 * @param available ob es sich schon verdienen lässt
 * @param reward    Schlüssel des Avatar-Teils, das das Abzeichen freischaltet, sonst {@code null}
 */
@Schema(description = "Abzeichen mit Fortschritt", example = """
        {"key": "MOVIES_10", "category": "MOVIES", "earned": false, "earnedAt": null, "progress": 7, "goal": 10,
         "detail": null, "available": true, "reward": "outfit_usher_vest"}""")
public record BadgeResponse(
        BadgeKey key,
        BadgeCategory category,
        boolean earned,
        Instant earnedAt,
        int progress,
        int goal,
        String detail,
        boolean available,
        String reward) {
}
