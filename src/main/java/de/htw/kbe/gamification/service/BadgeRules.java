package de.htw.kbe.gamification.service;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.entry.dto.WatchedMovie;
import de.htw.kbe.gamification.dto.BadgeKey;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Berechnet den Fortschritt aller Abzeichen aus den gesehenen Filmen. Ohne Datenbank und ohne TMDB, damit
 * sich jede Regel einzeln testen lässt.
 */
final class BadgeRules {

    private static final int DECADE = 10;

    private BadgeRules() {
    }

    /**
     * Stand eines Abzeichens.
     *
     * @param progress bisheriger Stand, höchstens {@code goal}
     * @param goal     Ziel ab 1
     * @param detail   Zusatz wie der Name einer Filmreihe, sonst {@code null}
     */
    record Progress(int progress, int goal, String detail) {

        /**
         * Ob das Ziel erreicht ist.
         *
         * @return {@code true} ab dem Ziel
         */
        boolean reached() {
            return progress >= goal;
        }
    }

    /**
     * Fortschritt aller Abzeichen.
     *
     * @param watched     gesehene Filme
     * @param facts       Merkmale der gesehenen Filme; fehlende Filme zählen nur bei Anzahl und Marathon
     * @param collections Filmreihen, zu denen mindestens ein gesehener Film gehört
     * @return Fortschritt je Abzeichen, in der Reihenfolge von {@link BadgeKey}
     */
    static Map<BadgeKey, Progress> evaluate(Collection<WatchedMovie> watched, Collection<MovieFacts> facts,
            Collection<CollectionFacts> collections) {
        Map<Long, MovieFacts> byId = facts.stream()
                .collect(Collectors.toMap(MovieFacts::tmdbId, Function.identity(), (first, second) -> first));
        Set<Long> watchedIds = watched.stream().map(WatchedMovie::tmdbId).collect(Collectors.toSet());
        int count = watchedIds.size();

        Map<BadgeKey, Progress> result = new EnumMap<>(BadgeKey.class);
        for (BadgeKey key : BadgeKey.values()) {
            result.put(key, capped(0, key.goal(), null));
        }
        for (BadgeKey key : new BadgeKey[] {BadgeKey.FIRST_MOVIE, BadgeKey.MOVIES_10, BadgeKey.MOVIES_50,
                BadgeKey.MOVIES_100, BadgeKey.MOVIES_500}) {
            result.put(key, capped(count, key.goal(), null));
        }
        result.put(BadgeKey.SIX_DECADES, capped(decades(watchedIds, byId), BadgeKey.SIX_DECADES.goal(), null));
        result.put(BadgeKey.TEN_GENRES, capped(genres(watchedIds, byId), BadgeKey.TEN_GENRES.goal(), null));
        result.put(BadgeKey.MARATHON, capped(bestDay(watched), BadgeKey.MARATHON.goal(), null));
        bestCollection(watchedIds, collections).ifPresent(best -> result.put(BadgeKey.COLLECTION_COMPLETE, best));
        return result;
    }

    private static Progress capped(int progress, int goal, String detail) {
        return new Progress(Math.min(progress, goal), goal, detail);
    }

    private static int decades(Set<Long> watchedIds, Map<Long, MovieFacts> byId) {
        return (int) watchedIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .map(MovieFacts::year)
                .filter(Objects::nonNull)
                .map(year -> year / DECADE)
                .distinct()
                .count();
    }

    private static int genres(Set<Long> watchedIds, Map<Long, MovieFacts> byId) {
        return (int) watchedIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .flatMap(movie -> movie.genreIds().stream())
                .distinct()
                .count();
    }

    /** Meiste Filme an einem Tag; Einträge ohne Datum zählen nicht. */
    private static int bestDay(Collection<WatchedMovie> watched) {
        Map<LocalDate, Long> perDay = watched.stream()
                .map(WatchedMovie::watchedOn)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return perDay.values().stream().mapToInt(Long::intValue).max().orElse(0);
    }

    /**
     * Die Filmreihe, die am weitesten ist: zuerst nach Anteil gesehener Teile, dann nach Anzahl. Reihen mit
     * weniger als zwei erschienenen Teilen zählen nicht.
     */
    private static Optional<Progress> bestCollection(Set<Long> watchedIds, Collection<CollectionFacts> collections) {
        return collections.stream()
                .filter(collection -> collection.releasedPartIds().size() >= 2)
                .map(collection -> new Progress(
                        (int) collection.releasedPartIds().stream().filter(watchedIds::contains).count(),
                        collection.releasedPartIds().size(),
                        collection.name()))
                .filter(progress -> progress.progress() > 0)
                .max(Comparator.comparingDouble((Progress progress) -> (double) progress.progress() / progress.goal())
                        .thenComparingInt(Progress::progress));
    }
}
