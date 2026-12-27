package de.htw.kbe.gamification.service;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.ListedMovie;
import de.htw.kbe.gamification.service.MilestoneData.Seen;
import de.htw.kbe.gamification.service.MilestoneRules.Progress;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;
import java.time.temporal.TemporalAdjusters;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Eigene Regeln der Meilensteine aus dem Google Sheet, je Schlüssel eine ({@code MilestoneType.SPECIAL}). Ohne
 * Datenbank und ohne TMDB, damit sich jede Regel einzeln testen lässt.
 *
 * <p>Schlüssel ohne Regel hängen an Funktionen, die es noch nicht gibt (Import, Scan, Swipes, Minispiele,
 * Trailer-Feed, Match, Challenges, Quiz). Kommt eine dieser Funktionen dazu, bekommt sie hier ihre Regel.
 */
final class SpecialRules {

    /** Alle nicht versteckten Meilensteine; die Regel braucht den Stand der übrigen, siehe {@code BadgeService}. */
    static final String ALL_MILESTONES = "ALL_MILESTONES";

    private static final int COMEDY = 35;
    private static final int HORROR = 27;
    private static final int ROMANCE = 10_749;

    private static final long LORD_OF_THE_RINGS = 119;
    private static final long HOBBIT = 121_938;
    private static final long JAMES_BOND = 645;

    private static final long DIE_HARD = 562;
    private static final long GROUNDHOG_DAY = 137;
    private static final long FIGHT_CLUB = 550;
    private static final long HITCHHIKERS_GUIDE = 7453;
    private static final long TITANIC = 597;
    /** Drei Filme mit Tobey Maguire, zwei mit Andrew Garfield, drei mit Tom Holland, „A New Universe“. */
    private static final Set<Long> SPIDER_MAN = Set.of(557L, 558L, 559L, 1930L, 102_382L, 315_635L, 429_617L,
            634_649L, 324_857L);

    private static final int SHORT_MINUTES = 20;
    private static final int LONG_MINUTES = 150;
    private static final int VERY_LONG_MINUTES = 180;
    private static final int MINUTES_PER_HOUR = 60;
    private static final int SOUND_FILM_YEAR = 1930;
    private static final int CENTURY = 100;
    private static final int DECADE = 10;
    private static final int EIGHTIES = 1980;
    private static final int NINETIES = 1990;
    private static final int FIRST_DECADE = 1950;
    private static final int LAST_DECADE = 2020;
    private static final int MIN_SERIES_PARTS = 3;
    private static final int FEW_VOTES = 100;
    private static final double LOW_AVERAGE = 5;
    private static final int UNLUCKY_DAY = 13;
    private static final BigDecimal WORST = BigDecimal.ZERO;
    private static final BigDecimal GREAT = new BigDecimal("8.5");
    private static final BigDecimal PERFECT = BigDecimal.TEN;
    private static final MonthDay HALLOWEEN = MonthDay.of(Month.OCTOBER, 31);
    private static final MonthDay GROUNDHOG = MonthDay.of(Month.FEBRUARY, 2);
    private static final MonthDay CHRISTMAS_START = MonthDay.of(Month.DECEMBER, 24);
    private static final MonthDay CHRISTMAS_END = MonthDay.of(Month.DECEMBER, 26);
    private static final Set<String> FAMILIAR_LANGUAGES = Set.of("de", "en");

    private static final Map<String, Rule> RULES = rules();

    private SpecialRules() {
    }

    /** Berechnet den Fortschritt aus den Daten einer Person und dem Zielwert. */
    @FunctionalInterface
    private interface Rule {
        Progress progress(MilestoneData data, int target);
    }

    /**
     * Ob es zu einem Schlüssel schon eine Regel gibt.
     *
     * @param key Schlüssel
     * @return {@code false}, solange die nötige Funktion der App fehlt
     */
    static boolean isKnown(String key) {
        return ALL_MILESTONES.equals(key) || RULES.containsKey(key);
    }

    /**
     * Fortschritt eines Meilensteins mit eigener Regel; ohne Regel bleibt er bei 0.
     *
     * @param key    Schlüssel
     * @param target Zielwert
     * @param data   Daten der Person
     * @return Fortschritt
     */
    static Progress progress(String key, int target, MilestoneData data) {
        Rule rule = RULES.get(key);
        return rule == null ? MilestoneRules.capped(0, target) : rule.progress(data, target);
    }

    private static Map<String, Rule> rules() {
        Map<String, Rule> rules = new HashMap<>();
        addListRules(rules);
        addMovieRules(rules);
        addGenreRules(rules);
        addCollectionRules(rules);
        addPeopleAndCountryRules(rules);
        addRatingAndGroupRules(rules);
        addDateRules(rules);
        return Map.copyOf(rules);
    }

    private static void addListRules(Map<String, Rule> rules) {
        rules.put("AVATAR_SAVED", once(MilestoneData::avatarSaved));
        rules.put("WATCHLIST_10", count(data -> (int) data.list().stream()
                .filter(entry -> entry.status() == EntryStatus.WATCHLIST).count()));
        rules.put("WATCHLIST_KEPT", once(MilestoneData::fromWatchlist));
        rules.put("TAGS_10", count(data -> (int) data.list().stream()
                .flatMap(entry -> entry.tags().stream()).distinct().count()));
        rules.put("FIRST_REWATCH", entries(entry -> entry.rewatchCount() > 0));
        rules.put("WEEKEND_5", count(SpecialRules::bestWeekend));
        rules.put("EVERY_MONTH", count(SpecialRules::monthsInBestYear));
        rules.put("FIGHT_CLUB", entries(entry -> entry.tmdbId() == FIGHT_CLUB && entry.rating() == null));
        rules.put("TITANIC", entries(entry -> entry.tmdbId() == TITANIC));
        rules.put("ANSWER_42", SpecialRules::answer);
    }

    private static void addMovieRules(Map<String, Rule> rules) {
        Rule hours = count(data -> data.seen().stream().filter(seen -> seen.facts().runtime() != null)
                .mapToInt(seen -> seen.facts().runtime() * (seen.entry().rewatchCount() + 1)).sum()
                / MINUTES_PER_HOUR);
        rules.put("HOURS_24", hours);
        rules.put("HOURS_168", hours);
        rules.put("SHORT_MOVIE", runtime(minutes -> minutes > 0 && minutes < SHORT_MINUTES));
        rules.put("LONG_MOVIE", runtime(minutes -> minutes >= VERY_LONG_MINUTES));
        rules.put("LONG_MOVIES_10", runtime(minutes -> minutes >= LONG_MINUTES));
        rules.put("RELEASE_DAY", movies(seen -> seen.entry().watchedOn() != null
                && seen.facts().cinemaDates().contains(seen.entry().watchedOn())));
        rules.put("BEFORE_1930", year(year -> year < SOUND_FILM_YEAR));
        rules.put("CENTURY_OLD", count(data -> (int) data.seen().stream()
                .map(seen -> seen.facts().releaseDate()).filter(Objects::nonNull)
                .filter(date -> !date.isAfter(data.today().minusYears(CENTURY))).count()));
        rules.put("EIGHTIES_20", year(year -> decade(year) == EIGHTIES));
        rules.put("NINETIES_20", year(year -> decade(year) == NINETIES));
        rules.put("EVERY_DECADE", count(data -> (int) data.seen().stream()
                .map(seen -> seen.facts().year()).filter(Objects::nonNull).map(SpecialRules::decade)
                .filter(decade -> decade >= FIRST_DECADE && decade <= LAST_DECADE).distinct().count()));
    }

    /** Genre-IDs von TMDB. */
    private static void addGenreRules(Map<String, Rule> rules) {
        rules.put("COMEDY_25", genre(COMEDY));
        rules.put("ACTION_25", genre(28));
        rules.put("DRAMA_25", genre(18));
        rules.put("HORROR_25", genre(HORROR));
        rules.put("HORROR_50", genre(HORROR));
        rules.put("SCIFI_25", genre(878));
        rules.put("CRIME_25", genre(80));
        rules.put("THRILLER_25", genre(53));
        rules.put("WESTERN_25", genre(37));
        rules.put("ROMANCE_25", genre(ROMANCE));
        rules.put("ANIMATION_25", genre(16));
        rules.put("FANTASY_25", genre(14));
        rules.put("DOCUMENTARY_25", genre(99));
        rules.put("MUSIC_10", genre(10_402));
        rules.put("MOOD_SWINGS", once(SpecialRules::hasMoodSwing));
    }

    /** IDs der Filmreihen (Collections) von TMDB. */
    private static void addCollectionRules(Map<String, Rule> rules) {
        Rule completed = count(SpecialRules::completedSeries);
        rules.put("COLLECTIONS_5", completed);
        rules.put("COLLECTIONS_10", completed);
        rules.put("LORD_OF_THE_RINGS", collection(LORD_OF_THE_RINGS));
        rules.put("MIDDLE_EARTH", SpecialRules::middleEarth);
        rules.put("HARRY_POTTER", collection(1241));
        rules.put("STAR_WARS", collection(10));
        rules.put("BACK_TO_THE_FUTURE", collection(264));
        rules.put("GODFATHER", collection(230));
        rules.put("MATRIX", collection(2344));
        rules.put("AVENGERS", collection(86_311));
        rules.put("SPIDER_MAN", entries(entry -> SPIDER_MAN.contains(entry.tmdbId())));
        rules.put("JURASSIC_PARK", collection(328));
        rules.put("TOY_STORY", collection(10_194));
        rules.put("JAMES_BOND_10", movies(seen -> Objects.equals(seen.facts().collectionId(), JAMES_BOND)));
        rules.put("JAMES_BOND_ALL", collection(JAMES_BOND));
        rules.put("SERIES_IN_ONE_DAY", count(data -> largest(data.seen().stream()
                .filter(seen -> seen.facts().collectionId() != null && seen.entry().watchedOn() != null)
                .map(seen -> List.of(seen.facts().collectionId(), seen.entry().watchedOn())))));
        rules.put("WRONG_ORDER", count(SpecialRules::wrongOrders));
    }

    private static void addPeopleAndCountryRules(Map<String, Rule> rules) {
        Rule director = count(data -> largest(data.seen().stream()
                .flatMap(seen -> seen.facts().directorIds().stream())));
        rules.put("DIRECTOR_5", director);
        rules.put("DIRECTOR_10", director);
        rules.put("ACTOR_10", count(data -> largest(data.seen().stream()
                .flatMap(seen -> seen.facts().castIds().stream()))));
        rules.put("WOMEN_DIRECTORS_10", movies(seen -> seen.facts().directedByWoman()));
        rules.put("FOREIGN_LANGUAGE_5", movies(seen -> seen.facts().language() != null
                && !FAMILIAR_LANGUAGES.contains(seen.facts().language())));
        rules.put("COUNTRIES_10", count(data -> (int) countries(data).count()));
        rules.put("SIX_CONTINENTS", count(data -> (int) countries(data)
                .map(Continent::of).flatMap(Optional::stream).distinct().count()));
        rules.put("GERMAN_10", movies(seen -> seen.facts().countries().contains("DE")));
    }

    private static void addRatingAndGroupRules(Map<String, Rule> rules) {
        rules.put("TEN_POINTS_10", entries(entry -> isRated(entry, PERFECT)));
        rules.put("ZERO_POINTS", entries(entry -> isRated(entry, WORST)));
        rules.put("NINE_RATINGS", count(data -> (int) data.watched().stream()
                .map(ListedMovie::rating).filter(Objects::nonNull).map(BigDecimal::stripTrailingZeros)
                .distinct().count()));
        rules.put("HIDDEN_GEM", movies(seen -> isGreat(seen.entry()) && seen.facts().voteCount() != null
                && seen.facts().voteCount() < FEW_VOTES));
        rules.put("AGAINST_THE_TIDE", movies(seen -> isGreat(seen.entry()) && hasLowAverage(seen.facts())));
        rules.put("GROUP_FOUNDED", once(data -> data.groups().foundedWithOthers()));
        rules.put("GROUP_OF_5", count(data -> data.groups().largestGroup()));
        rules.put("HEATED_DEBATE", count(data -> (int) data.watched().stream()
                .filter(entry -> isRated(entry, PERFECT))
                .filter(entry -> data.dislikedByOthers().contains(entry.tmdbId())).count()));
    }

    private static void addDateRules(Map<String, Rule> rules) {
        rules.put("FRIDAY_13", horrorOn(date -> date.getDayOfMonth() == UNLUCKY_DAY
                && date.getDayOfWeek() == DayOfWeek.FRIDAY));
        rules.put("HALLOWEEN", horrorOn(date -> MonthDay.from(date).equals(HALLOWEEN)));
        rules.put("DIE_HARD_CHRISTMAS", movieOn(DIE_HARD, date -> !MonthDay.from(date).isBefore(CHRISTMAS_START)
                && !MonthDay.from(date).isAfter(CHRISTMAS_END)));
        rules.put("GROUNDHOG_DAY", movieOn(GROUNDHOG_DAY, date -> MonthDay.from(date).equals(GROUNDHOG)));
    }

    private static Rule count(ToIntFunction<MilestoneData> counter) {
        return (data, target) -> MilestoneRules.capped(counter.applyAsInt(data), target);
    }

    private static Rule once(Predicate<MilestoneData> condition) {
        return count(data -> condition.test(data) ? 1 : 0);
    }

    private static Rule entries(Predicate<ListedMovie> condition) {
        return count(data -> (int) data.watched().stream().filter(condition).count());
    }

    private static Rule movies(Predicate<Seen> condition) {
        return count(data -> (int) data.seen().stream().filter(condition).count());
    }

    private static Rule runtime(Predicate<Integer> condition) {
        return movies(seen -> seen.facts().runtime() != null && condition.test(seen.facts().runtime()));
    }

    private static Rule year(Predicate<Integer> condition) {
        return movies(seen -> seen.facts().year() != null && condition.test(seen.facts().year()));
    }

    private static Rule genre(int genreId) {
        return movies(seen -> seen.facts().genreIds().contains(genreId));
    }

    private static Rule horrorOn(Predicate<LocalDate> condition) {
        return movies(seen -> seen.facts().genreIds().contains(HORROR) && seen.entry().watchedOn() != null
                && condition.test(seen.entry().watchedOn()));
    }

    private static Rule movieOn(long tmdbId, Predicate<LocalDate> condition) {
        return entries(entry -> entry.tmdbId() == tmdbId && entry.watchedOn() != null
                && condition.test(entry.watchedOn()));
    }

    /** Alle erschienenen Teile einer Reihe; ihre Zahl kennt die App erst, wenn ein Teil gesehen ist. */
    private static Rule collection(long collectionId) {
        return (data, target) -> data.collections().stream()
                .filter(collection -> collection.id() == collectionId && !collection.releasedPartIds().isEmpty())
                .findFirst()
                .map(collection -> new Progress(watchedParts(data, collection), collection.releasedPartIds().size(),
                        null))
                .orElse(MilestoneRules.capped(0, target));
    }

    private static Progress middleEarth(MilestoneData data, int target) {
        int half = target / 2;
        Progress rings = collection(LORD_OF_THE_RINGS).progress(data, half);
        Progress hobbit = collection(HOBBIT).progress(data, half);
        return new Progress(rings.progress() + hobbit.progress(), rings.goal() + hobbit.goal(), null);
    }

    /** 42 Filme; ohne „Per Anhalter durch die Galaxis“ bleibt der Stand einen Film davor stehen. */
    private static Progress answer(MilestoneData data, int target) {
        List<ListedMovie> watched = data.watched();
        boolean guide = watched.stream().anyMatch(entry -> entry.tmdbId() == HITCHHIKERS_GUIDE);
        return MilestoneRules.capped(guide ? watched.size() : Math.min(watched.size(), target - 1), target);
    }

    private static int watchedParts(MilestoneData data, CollectionFacts collection) {
        Set<Long> watched = data.watched().stream().map(ListedMovie::tmdbId).collect(Collectors.toSet());
        return (int) collection.releasedPartIds().stream().filter(watched::contains).count();
    }

    private static int completedSeries(MilestoneData data) {
        return (int) data.collections().stream()
                .filter(collection -> collection.releasedPartIds().size() >= MIN_SERIES_PARTS)
                .filter(collection -> watchedParts(data, collection) == collection.releasedPartIds().size())
                .count();
    }

    /**
     * Reihen, deren zweiter Teil vor dem ersten gesehen wurde. Wurde der erste Teil erneut gesehen, ist das Datum
     * des ersten Sehens nicht mehr bekannt; dann zählt die Reihe nicht.
     */
    private static int wrongOrders(MilestoneData data) {
        Map<Long, ListedMovie> byId = data.watched().stream()
                .collect(Collectors.toMap(ListedMovie::tmdbId, Function.identity(), (first, second) -> first));
        return (int) data.collections().stream()
                .map(CollectionFacts::releasedPartIds)
                .filter(parts -> parts.size() > 1)
                .filter(parts -> isBefore(byId.get(parts.get(1)), byId.get(parts.get(0))))
                .count();
    }

    private static boolean isBefore(ListedMovie second, ListedMovie first) {
        return second != null && first != null && first.rewatchCount() == 0
                && second.watchedOn() != null && first.watchedOn() != null
                && second.watchedOn().isBefore(first.watchedOn());
    }

    /** Drei verschiedene Filme an einem Tag: Komödie, Horror und Liebesfilm. */
    private static boolean hasMoodSwing(MilestoneData data) {
        Map<LocalDate, List<Seen>> days = data.seen().stream()
                .filter(seen -> seen.entry().watchedOn() != null)
                .collect(Collectors.groupingBy(seen -> seen.entry().watchedOn()));
        return days.values().stream().anyMatch(day -> withGenre(day, COMEDY)
                .anyMatch(comedy -> withGenre(day, HORROR).filter(horror -> !horror.equals(comedy))
                        .anyMatch(horror -> withGenre(day, ROMANCE)
                                .anyMatch(romance -> !romance.equals(comedy) && !romance.equals(horror)))));
    }

    private static Stream<Seen> withGenre(Collection<Seen> movies, int genreId) {
        return movies.stream().filter(seen -> seen.facts().genreIds().contains(genreId));
    }

    private static int bestWeekend(MilestoneData data) {
        return largest(data.watched().stream().map(ListedMovie::watchedOn).filter(Objects::nonNull)
                .filter(date -> date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY)
                .map(date -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY))));
    }

    private static int monthsInBestYear(MilestoneData data) {
        return data.watched().stream().map(ListedMovie::watchedOn).filter(Objects::nonNull)
                .collect(Collectors.groupingBy(LocalDate::getYear,
                        Collectors.mapping(LocalDate::getMonth, Collectors.toSet())))
                .values().stream().mapToInt(Set::size).max().orElse(0);
    }

    private static Stream<String> countries(MilestoneData data) {
        return data.seen().stream().flatMap(seen -> seen.facts().countries().stream()).distinct();
    }

    /** Wie oft der häufigste Wert vorkommt. */
    private static int largest(Stream<?> values) {
        return values.collect(Collectors.groupingBy(Function.<Object>identity(), Collectors.counting()))
                .values().stream().mapToInt(Long::intValue).max().orElse(0);
    }

    private static int decade(int year) {
        return year / DECADE * DECADE;
    }

    private static boolean isRated(ListedMovie entry, BigDecimal rating) {
        return entry.rating() != null && entry.rating().compareTo(rating) == 0;
    }

    private static boolean isGreat(ListedMovie entry) {
        return entry.rating() != null && entry.rating().compareTo(GREAT) >= 0;
    }

    /** Filme ohne Stimmen haben bei TMDB die Wertung 0 und zählen nicht. */
    private static boolean hasLowAverage(MovieFacts facts) {
        return facts.voteAverage() != null && facts.voteCount() != null && facts.voteCount() > 0
                && facts.voteAverage() < LOW_AVERAGE;
    }
}
