package de.htw.kbe.discovery.service;

import de.htw.kbe.catalog.dto.MovieFeatures;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.discovery.dto.TasteCategory;
import de.htw.kbe.discovery.dto.TasteProfileResponse;
import de.htw.kbe.discovery.dto.TasteWeight;
import de.htw.kbe.discovery.entity.TasteProfile;
import de.htw.kbe.discovery.repository.TasteProfileRepository;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.ListedMovie;
import de.htw.kbe.entry.service.EntryService;
import de.htw.kbe.user.service.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Geschmacksprofil aus der Filmliste: Bewertungen, gesehene Filme ohne Bewertung, erneutes Sehen und
 * Watchlist. Abgebrochene Filme zählen nicht. Es wird bei jedem Abruf neu berechnet und gespeichert; Swipes,
 * Duelle und der Trailer-Feed kommen mit ihren Funktionen dazu. Das Profil ist privat.
 */
@ApplicationScoped
public class TasteProfileService {

    /** So viele Genres zeigt die Antwort höchstens. */
    static final int MAX_GENRES = 10;

    /** So viele Jahrzehnte zeigt die Antwort höchstens. */
    static final int MAX_DECADES = 10;

    /** So viele Stichwörter zeigt die Antwort höchstens. */
    static final int MAX_KEYWORDS = 10;

    /** So viele Personen je Art (Regie, Hauptrollen) zeigt die Antwort höchstens. */
    static final int MAX_PEOPLE = 6;

    private final UserService users;
    private final EntryService entries;
    private final CatalogService catalog;
    private final TasteProfileRepository profiles;
    private final MoviesRusConfig config;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param users    Konten
     * @param entries  Filmliste
     * @param catalog  Merkmale der Filme aus dem Zwischenspeicher
     * @param profiles gespeicherte Profile
     * @param config   Einstellungen
     * @param clock    Uhr
     */
    public TasteProfileService(UserService users, EntryService entries, CatalogService catalog,
            TasteProfileRepository profiles, MoviesRusConfig config, Clock clock) {
        this.users = users;
        this.entries = entries;
        this.catalog = catalog;
        this.profiles = profiles;
        this.config = config;
        this.clock = clock;
    }

    /**
     * Berechnet das eigene Geschmacksprofil neu und speichert es.
     *
     * @param userId angemeldete Person
     * @return Profil mit den stärksten Merkmalen je Art
     * @throws de.htw.kbe.common.ResourceNotFoundException wenn es das Konto nicht mehr gibt
     */
    @Transactional
    public TasteProfileResponse profile(long userId) {
        users.requireExisting(userId);
        // Abgebrochene Filme werden nicht getrackt; sie zählen weder im Profil noch in basedOn
        List<ListedMovie> facts = entries.listedMovies(userId).stream()
                .filter(entry -> entry.status() != EntryStatus.DROPPED)
                .toList();
        MoviesRusConfig.Taste taste = config.taste();
        Map<Long, MovieFeatures> features = catalog.movieFeatures(
                facts.stream().map(ListedMovie::tmdbId).toList(), taste.keywordsPerMovie(), taste.castPerMovie())
                .stream()
                .collect(Collectors.toMap(MovieFeatures::tmdbId, Function.identity()));
        ZoneId zone = ZoneId.of(config.timeZone());
        Instant now = clock.instant();
        List<TasteMath.Signal> signals = new ArrayList<>();
        for (ListedMovie entry : facts) {
            MovieFeatures movie = features.get(entry.tmdbId());
            double value = value(entry, taste);
            if (movie != null && value != 0) {
                signals.add(new TasteMath.Signal(value, day(entry, zone), movie));
            }
        }
        Map<TasteCategory, Map<String, TasteWeight>> weights =
                TasteMath.weights(signals, LocalDate.ofInstant(now, zone), taste.halfLifeDays());
        profiles.insertIfMissing(userId, now);
        TasteProfile profile = profiles.findByUser(userId).orElseThrow();
        profile.replaceWeights(weights, now);
        return new TasteProfileResponse(now, basis(facts),
                TasteMath.top(weights.get(TasteCategory.GENRE), MAX_GENRES),
                TasteMath.top(weights.get(TasteCategory.DECADE), MAX_DECADES),
                TasteMath.top(weights.get(TasteCategory.KEYWORD), MAX_KEYWORDS),
                TasteMath.top(weights.get(TasteCategory.DIRECTOR), MAX_PEOPLE),
                TasteMath.top(weights.get(TasteCategory.ACTOR), MAX_PEOPLE));
    }

    /** Beitrag eines Eintrags; erneutes Sehen bringt etwas dazu, abgebrochene Filme zählen nicht. */
    static double value(ListedMovie entry, MoviesRusConfig.Taste taste) {
        return switch (entry.status()) {
            case WATCHED -> (entry.rating() == null ? taste.watchedUnrated()
                    : TasteMath.ratingValue(entry.rating(), taste.ratingNeutral(), taste.ratingDivisor()))
                    + taste.rewatchBonus() * Math.min(entry.rewatchCount(), taste.maxRewatches());
            case WATCHLIST -> taste.watchlist();
            case DROPPED -> 0;
        };
    }

    /** Tag des Signals: das Gesehen-Datum, sonst der Tag des Speicherns. */
    private static LocalDate day(ListedMovie entry, ZoneId zone) {
        return entry.watchedOn() != null ? entry.watchedOn() : LocalDate.ofInstant(entry.createdAt(), zone);
    }

    private static TasteProfileResponse.Basis basis(List<ListedMovie> facts) {
        int rated = 0;
        int unrated = 0;
        int watchlist = 0;
        for (ListedMovie entry : facts) {
            if (entry.status() == EntryStatus.WATCHED && entry.rating() != null) {
                rated++;
            } else if (entry.status() == EntryStatus.WATCHED) {
                unrated++;
            } else if (entry.status() == EntryStatus.WATCHLIST) {
                watchlist++;
            }
        }
        return new TasteProfileResponse.Basis(rated, unrated, watchlist);
    }
}
