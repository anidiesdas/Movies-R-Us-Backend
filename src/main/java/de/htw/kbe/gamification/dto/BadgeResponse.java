package de.htw.kbe.gamification.dto;

import java.time.Instant;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Abzeichen mit Fortschritt. Abzeichen sind Meilensteine mit Namen, die das Team in der Verwaltung pflegt.
 *
 * @param key       Schlüssel des Meilensteins
 * @param category  Gruppe in der Anzeige
 * @param type      Regel, z. B. {@code MOVIES_WATCHED}
 * @param nameDe    deutscher Name
 * @param nameEn    englischer Name
 * @param earned    ob die Person es hat
 * @param earnedAt  wann sie es bekommen hat, sonst {@code null}
 * @param progress  bisheriger Stand, höchstens {@code goal}
 * @param goal      Ziel
 * @param detail    Zusatz, bei Filmreihen der Name der Reihe, die am weitesten ist; sonst {@code null}
 * @param available ob es sich schon verdienen lässt
 * @param rewards   Schlüssel der Avatar-Teile, die das Abzeichen freischaltet
 * @param hidden        ob er versteckt ist, bis man ihn erreicht hat
 * @param descriptionDe Voraussetzung aus dem Google Sheet; {@code null}, wenn das Frontend sie aus Regel und Ziel baut
 * @param descriptionEn englische Voraussetzung oder {@code null}
 * @param imageUrl      Pfad zum hochgeladenen Icon oder {@code null}, wenn das Frontend sein eigenes zeigt
 * @param pinPosition   Platz 1 bis 3, wenn es im Profil angepinnt ist, sonst {@code null}
 * @param xp            Punkte, die es dafür gibt; bei erreichten die gutgeschriebenen, für Level immer 0
 */
@Schema(description = "Abzeichen mit Fortschritt", example = """
        {"key": "MOVIES_10", "category": "MOVIES", "type": "MOVIES_WATCHED", "nameDe": "10 Filme",
         "nameEn": "10 movies", "earned": false, "earnedAt": null, "progress": 7, "goal": 10, "detail": null,
         "available": true, "rewards": ["outfit_usher_vest"], "hidden": false,
         "descriptionDe": "10 Filme gesehen", "descriptionEn": "10 movies watched",
         "imageUrl": null, "pinPosition": null, "xp": 25}""")
public record BadgeResponse(
        String key,
        BadgeCategory category,
        MilestoneType type,
        String nameDe,
        String nameEn,
        boolean earned,
        Instant earnedAt,
        int progress,
        int goal,
        String detail,
        boolean available,
        List<String> rewards,
        boolean hidden,
        String descriptionDe,
        String descriptionEn,
        String imageUrl,
        Integer pinPosition,
        int xp) {

    /**
     * Dasselbe Abzeichen mit anderem Platz im Profil.
     *
     * @param position Platz 1 bis 3 oder {@code null}
     * @return Kopie mit neuem Platz
     */
    public BadgeResponse withPinPosition(Integer position) {
        return new BadgeResponse(key, category, type, nameDe, nameEn, earned, earnedAt, progress, goal, detail,
                available, rewards, hidden, descriptionDe, descriptionEn, imageUrl, position, xp);
    }
}
