package de.htw.kbe.social.service;

import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.entry.dto.EntryFacts;
import de.htw.kbe.entry.dto.EntryResponse;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.service.EntryService;
import de.htw.kbe.gamification.dto.BadgeResponse;
import de.htw.kbe.gamification.service.AvatarService;
import de.htw.kbe.gamification.service.BadgeService;
import de.htw.kbe.gamification.service.XpService;
import de.htw.kbe.social.dto.ProfileActivity;
import de.htw.kbe.social.dto.ProfileBadge;
import de.htw.kbe.social.dto.ProfileCounts;
import de.htw.kbe.social.dto.ProfileGenre;
import de.htw.kbe.social.dto.ProfileResponse;
import de.htw.kbe.social.dto.ProfileStats;
import de.htw.kbe.user.dto.UserPublicResponse;
import de.htw.kbe.user.service.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Stellt das Profil einer Person zusammen. Jede angemeldete Person darf jedes Profil sehen, wie bei einem
 * öffentlichen Steam-Profil; die E-Mail-Adresse steht nie darin.
 */
@ApplicationScoped
public class ProfileService {

    /** Zuletzt gesehene Filme auf dem Profil. */
    static final int RECENT_ACTIVITY = 5;
    /** Filme der Watchlist auf dem Profil. */
    static final int WATCHLIST_PREVIEW = 6;
    /** Meistgesehene Genres auf dem Profil. */
    static final int TOP_GENRES = 5;
    /** Abzeichen auf dem Profil. */
    static final int BADGE_PREVIEW = 6;
    /** Freunde auf dem Profil. */
    static final int FRIEND_PREVIEW = 6;

    private final UserService users;
    private final EntryService entries;
    private final CatalogService catalog;
    private final XpService xp;
    private final BadgeService badges;
    private final AvatarService avatars;
    private final FriendService friends;
    private final CommentService comments;
    private final MoviesRusConfig config;
    private final Clock clock;

    /**
     * Erstellt den Service.
     *
     * @param users    Konten
     * @param entries  Filmlisten
     * @param catalog  Filmzwischenspeicher
     * @param xp       Erfahrungspunkte
     * @param badges   Abzeichen
     * @param avatars  Avatare
     * @param friends  Freundschaften
     * @param comments Kommentare
     * @param config   Einstellungen, z. B. die Zeitzone
     * @param clock    Uhr
     */
    public ProfileService(UserService users, EntryService entries, CatalogService catalog, XpService xp,
            BadgeService badges, AvatarService avatars, FriendService friends, CommentService comments,
            MoviesRusConfig config, Clock clock) {
        this.users = users;
        this.entries = entries;
        this.catalog = catalog;
        this.xp = xp;
        this.badges = badges;
        this.avatars = avatars;
        this.friends = friends;
        this.comments = comments;
        this.config = config;
        this.clock = clock;
    }

    /**
     * Profil einer Person.
     *
     * @param viewerId angemeldete Person
     * @param username Nutzername, mit oder ohne @
     * @return Profil
     * @throws de.htw.kbe.common.ResourceNotFoundException wenn es den Nutzernamen nicht gibt
     */
    @Transactional
    public ProfileResponse profile(long viewerId, String username) {
        UserPublicResponse user = users.findPublic(username);
        long userId = user.id();
        List<EntryFacts> facts = entries.entryFacts(userId);
        List<EntryFacts> watched = facts.stream().filter(f -> f.status() == EntryStatus.WATCHED).toList();
        Map<Long, MovieFacts> movies = catalog.movieFacts(watched.stream().map(EntryFacts::tmdbId).toList())
                .stream().collect(Collectors.toMap(MovieFacts::tmdbId, Function.identity()));
        List<ProfileBadge> earned = badges.list(userId).stream()
                .filter(BadgeResponse::earned)
                .sorted(Comparator.comparing(BadgeResponse::earnedAt).reversed())
                .map(b -> new ProfileBadge(b.key(), b.category(), b.nameDe(), b.nameEn(), b.earnedAt()))
                .toList();
        ProfileCounts counts = new ProfileCounts(
                watched.size(),
                facts.stream().filter(f -> f.status() == EntryStatus.WATCHLIST).count(),
                watched.stream().filter(f -> f.rating() != null).count(),
                earned.size(),
                friends.countFriends(userId),
                comments.count(userId));
        return new ProfileResponse(userId, user.username(), user.bio(), user.createdAt(),
                avatars.findAll(List.of(userId)).get(userId),
                xp.progress(userId),
                friends.relation(viewerId, userId),
                counts,
                stats(watched, movies),
                topGenres(watched, movies),
                recentActivity(userId),
                watchlist(userId),
                earned.stream().limit(BADGE_PREVIEW).toList(),
                friends.friends(userId, FRIEND_PREVIEW));
    }

    private ProfileStats stats(List<EntryFacts> watched, Map<Long, MovieFacts> movies) {
        ZoneId zone = ZoneId.of(config.timeZone());
        int year = LocalDate.now(clock.withZone(zone)).getYear();
        long thisYear = watched.stream().filter(f -> watchedDay(f, zone).getYear() == year).count();
        long minutes = watched.stream()
                .mapToLong(f -> {
                    MovieFacts movie = movies.get(f.tmdbId());
                    Integer runtime = movie == null ? null : movie.runtime();
                    return runtime == null ? 0 : (long) runtime * (1 + f.rewatchCount());
                })
                .sum();
        long rewatches = watched.stream().mapToLong(EntryFacts::rewatchCount).sum();
        return new ProfileStats(thisYear, average(watched), minutes, rewatches);
    }

    private List<ProfileGenre> topGenres(List<EntryFacts> watched, Map<Long, MovieFacts> movies) {
        Map<Integer, List<EntryFacts>> byGenre = watched.stream()
                .filter(f -> movies.containsKey(f.tmdbId()))
                .flatMap(f -> movies.get(f.tmdbId()).genreIds().stream().map(genre -> Map.entry(genre, f)))
                .collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())));
        List<Integer> top = byGenre.entrySet().stream()
                .sorted(Comparator.<Map.Entry<Integer, List<EntryFacts>>>comparingInt(e -> e.getValue().size())
                        .reversed().thenComparing(Map.Entry::getKey))
                .limit(TOP_GENRES)
                .map(Map.Entry::getKey)
                .toList();
        Map<Integer, String> names = catalog.genreNames(top);
        return top.stream()
                .filter(names::containsKey)
                .map(genre -> new ProfileGenre(genre, names.get(genre), byGenre.get(genre).size(),
                        average(byGenre.get(genre))))
                .toList();
    }

    private List<ProfileActivity> recentActivity(long userId) {
        return entries.list(userId, EntryStatus.WATCHED, null, 0, RECENT_ACTIVITY).items().stream()
                .map(e -> new ProfileActivity(e.movie(), e.tmdbId(), e.rating(), e.watchedOn(), e.rewatchCount()))
                .toList();
    }

    private List<MovieSummaryResponse> watchlist(long userId) {
        return entries.list(userId, EntryStatus.WATCHLIST, null, 0, WATCHLIST_PREVIEW).items().stream()
                .map(EntryResponse::movie)
                .filter(Objects::nonNull)
                .toList();
    }

    private static LocalDate watchedDay(EntryFacts facts, ZoneId zone) {
        if (facts.watchedOn() != null) {
            return facts.watchedOn();
        }
        Instant created = facts.createdAt();
        return created.atZone(zone).toLocalDate();
    }

    private static BigDecimal average(Collection<EntryFacts> facts) {
        List<BigDecimal> ratings = facts.stream().map(EntryFacts::rating).filter(Objects::nonNull).toList();
        if (ratings.isEmpty()) {
            return null;
        }
        BigDecimal sum = ratings.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(ratings.size()), 2, RoundingMode.HALF_UP);
    }
}
