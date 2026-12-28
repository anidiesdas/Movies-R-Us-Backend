package de.htw.kbe.gamification.service;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.entry.dto.ListedMovie;
import de.htw.kbe.gamification.dto.MilestoneType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Berechnet den Fortschritt von Meilensteinen aus Regel und Zielwert. Ohne Datenbank und ohne TMDB, damit
 * sich jede Regel einzeln testen lässt.
 */
final class MilestoneRules {

    private static final int DECADE = 10;

    private MilestoneRules() {
    }

    /**
     * Stand eines Meilensteins.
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
     * Kennzahlen einer Person, aus denen sich jeder Meilenstein ergibt.
     *
     * @param watched              Anzahl gesehener Filme
     * @param rated                Anzahl gesehener und bewerteter Filme
     * @param decades              Anzahl Jahrzehnte
     * @param genres               Anzahl Genres
     * @param bestDay              meiste Filme an einem Tag
     * @param completedCollections Anzahl komplett gesehener Filmreihen
     * @param bestCollection       Filmreihe, die am weitesten ist, falls es eine gibt
     * @param level                aktuelles Level
     */
    record Stats(int watched, int rated, int decades, int genres, int bestDay, int completedCollections,
            Optional<Progress> bestCollection, int level) {

        /**
         * Dieselben Kennzahlen mit neuem Level, z. B. nachdem ein Meilenstein XP gebracht hat.
         *
         * @param newLevel aktuelles Level
         * @return Kopie mit neuem Level
         */
        Stats withLevel(int newLevel) {
            return new Stats(watched, rated, decades, genres, bestDay, completedCollections, bestCollection, newLevel);
        }
    }

    /**
     * Kennzahlen aus der Filmliste.
     *
     * @param watched     gesehene Filme
     * @param facts       Merkmale der gesehenen Filme; fehlende Filme zählen nur bei Anzahl und Marathon
     * @param collections Filmreihen, zu denen mindestens ein gesehener Film gehört
     * @param level       aktuelles Level
     * @return Kennzahlen
     */
    static Stats stats(Collection<ListedMovie> watched, Collection<MovieFacts> facts,
            Collection<CollectionFacts> collections, int level) {
        Map<Long, MovieFacts> byId = facts.stream()
                .collect(Collectors.toMap(MovieFacts::tmdbId, Function.identity(), (first, second) -> first));
        Set<Long> watchedIds = watched.stream().map(ListedMovie::tmdbId).collect(Collectors.toSet());
        Set<Long> ratedIds = watched.stream().filter(movie -> movie.rating() != null).map(ListedMovie::tmdbId)
                .collect(Collectors.toSet());
        int completed = (int) collections.stream()
                .filter(collection -> collection.releasedPartIds().size() >= 2)
                .filter(collection -> watchedIds.containsAll(collection.releasedPartIds()))
                .count();
        return new Stats(watchedIds.size(), ratedIds.size(), decades(watchedIds, byId), genres(watchedIds, byId),
                bestDay(watched), completed, bestCollection(watchedIds, collections), level);
    }

    /**
     * Fortschritt eines Meilensteins. Regeln, die es noch nicht gibt, stehen bei 0.
     *
     * <p>Bei „1 Filmreihe komplett gesehen“ zeigt der Fortschritt die Reihe, die am weitesten ist, mit ihrer
     * Zahl erschienener Teile als Ziel; ab zwei Reihen zählt nur noch die Zahl kompletter Reihen.
     *
     * @param type   Regel
     * @param target Zielwert ab 1
     * @param stats  Kennzahlen der Person
     * @return Fortschritt
     */
    static Progress progress(MilestoneType type, int target, Stats stats) {
        return switch (type) {
            case MOVIES_WATCHED -> capped(stats.watched(), target);
            case MOVIES_RATED -> capped(stats.rated(), target);
            case DECADES_WATCHED -> capped(stats.decades(), target);
            case GENRES_WATCHED -> capped(stats.genres(), target);
            case MOVIES_ON_ONE_DAY -> capped(stats.bestDay(), target);
            case LEVEL_REACHED -> capped(stats.level(), target);
            case COLLECTIONS_COMPLETED -> target == 1
                    ? stats.bestCollection().orElse(capped(0, target))
                    : capped(stats.completedCollections(), target);
            // Eigene Regeln brauchen den Schlüssel, siehe SpecialRules
            case SPECIAL, ONBOARDING_FINISHED, MOVIE_NIGHTS_JOINED, QUIZZES_WON -> capped(0, target);
        };
    }

    /**
     * Ob sich ein Meilenstein schon erreichen lässt.
     *
     * @param type Regel
     * @param key  Schlüssel; bei eigenen Regeln entscheidet er
     * @return {@code false}, solange die nötige Funktion der App fehlt
     */
    static boolean available(MilestoneType type, String key) {
        return type == MilestoneType.SPECIAL ? SpecialRules.isKnown(key) : type.available();
    }

    /**
     * Fortschritt, der höchstens das Ziel erreicht.
     *
     * @param progress bisheriger Stand
     * @param goal     Ziel
     * @return Fortschritt ohne Zusatz
     */
    static Progress capped(int progress, int goal) {
        return new Progress(Math.min(progress, goal), goal, null);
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
    private static int bestDay(Collection<ListedMovie> watched) {
        Map<LocalDate, Long> perDay = watched.stream()
                .map(ListedMovie::watchedOn)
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
