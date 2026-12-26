package de.htw.kbe.social.dto;

import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import de.htw.kbe.gamification.dto.AvatarResponse;
import de.htw.kbe.gamification.dto.ProgressResponse;
import java.time.Instant;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Profil einer Person wie bei Steam: Kopf mit Avatar, Nutzername, Bio und Level, dazu Zahlen, Statistiken,
 * Geschmack, letzte Aktivität, Watchlist, Abzeichen und Freunde. Ohne E-Mail-Adresse.
 *
 * @param id             Nutzer-ID
 * @param username       Nutzername ohne @
 * @param bio            kurzer Text über sich, leer ohne Angabe
 * @param createdAt      Zeitpunkt der Registrierung
 * @param avatar         Avatar oder {@code null}, solange die Person keinen hat
 * @param progress       Erfahrungspunkte, Level und Welt
 * @param friendship     Beziehung der angemeldeten Person zu diesem Profil
 * @param counts         Zahlen auf einen Blick
 * @param stats          die wichtigsten Statistiken
 * @param topGenres      meistgesehene Genres, höchstens fünf
 * @param recentActivity zuletzt gesehene Filme, höchstens fünf
 * @param watchlist      neueste Filme der Watchlist, höchstens sechs
 * @param badges         zuletzt erhaltene Abzeichen, höchstens sechs
 * @param friends        zuletzt gewonnene Freunde, höchstens sechs
 */
@Schema(description = "Profil einer Person", example = """
        {"id": 7, "username": "nora.films", "bio": "Ghibli, Nolan und zu viel Popcorn.",
         "createdAt": "2026-11-02T09:00:00Z", "avatar": null,
         "progress": {"xp": 1240, "level": 5, "maxLevel": 100, "levelXp": 1000, "nextLevelXp": 1500,
                      "world": "CINEMA_HALL", "worldName": "Kinosaal", "worldNumber": 1, "fieldInWorld": 5},
         "friendship": "FRIENDS",
         "counts": {"watched": 42, "watchlist": 12, "rated": 30, "badges": 4, "friends": 3, "comments": 2},
         "stats": {"watchedThisYear": 18, "averageRating": 3.85, "minutesWatched": 5160, "rewatches": 2},
         "topGenres": [{"tmdbId": 18, "name": "Drama", "count": 20, "averageRating": 4.1}],
         "recentActivity": [{"movie": null, "tmdbId": 157336, "rating": 4.5, "watchedOn": "2026-12-24",
                             "rewatchCount": 0}],
         "watchlist": [], "badges": [{"key": "FIRST_MOVIE", "category": "MOVIES", "nameDe": "Erster Film",
                                      "nameEn": "First movie", "earnedAt": "2026-11-02T10:00:00Z"}],
         "friends": []}""")
public record ProfileResponse(
        long id,
        String username,
        String bio,
        Instant createdAt,
        AvatarResponse avatar,
        ProgressResponse progress,
        FriendshipState friendship,
        ProfileCounts counts,
        ProfileStats stats,
        List<ProfileGenre> topGenres,
        List<ProfileActivity> recentActivity,
        List<MovieSummaryResponse> watchlist,
        List<ProfileBadge> badges,
        List<FriendResponse> friends) {
}
