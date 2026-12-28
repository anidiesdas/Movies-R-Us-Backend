package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.ListedMovie;
import de.htw.kbe.group.dto.GroupFacts;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SpecialRulesTest {

    private static final Instant SAVED = Instant.EPOCH;
    private static final String PERFECT = "10";
    private static final String EVERY_MONTH = "EVERY_MONTH";
    private static final String WRONG_ORDER = "WRONG_ORDER";
    private static final String MIDDLE_EARTH = "MIDDLE_EARTH";
    private static final String ANSWER_42 = "ANSWER_42";
    private static final String MOOD_SWINGS = "MOOD_SWINGS";
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 25);
    private static final LocalDate SATURDAY = LocalDate.of(2026, 12, 19);
    private static final int COMEDY = 35;
    private static final int HORROR = 27;
    private static final int ROMANCE = 10_749;

    @Test
    void progress_noData_everyRuleStaysUnreached() {
        for (String key : List.of("AVATAR_SAVED", EVERY_MONTH, WRONG_ORDER, MIDDLE_EARTH, ANSWER_42,
                MOOD_SWINGS, "DIRECTOR_5", "HOURS_24", "GROUP_OF_5")) {
            assertFalse(new Person().reached(key, 2), key);
        }
    }

    @Test
    void progress_unknownKey_isNotAvailableAndStaysAtZero() {
        assertFalse(SpecialRules.isKnown("SWIPES_100"));
        assertEquals(0, new Person().movie(1, SATURDAY).progress("SWIPES_100", 100));
        assertTrue(SpecialRules.isKnown(SpecialRules.ALL_MILESTONES));
    }

    @Test
    void list_watchlistTagsAndRewatches_areCounted() {
        Person person = new Person()
                .entry(new ListedMovie(1, EntryStatus.WATCHLIST, null, null, 0, List.of("sofa", "kino"), SAVED))
                .entry(new ListedMovie(2, EntryStatus.WATCHED, SATURDAY, null, 1, List.of("kino"), SAVED));

        assertEquals(1, person.progress("WATCHLIST_10", 10));
        assertEquals(2, person.progress("TAGS_10", 10));
        assertTrue(person.reached("FIRST_REWATCH", 1));
    }

    @Test
    void weekend_saturdayAndSundayTogether_butNotNextWeekend() {
        Person person = new Person().movie(1, SATURDAY).movie(2, SATURDAY.plusDays(1))
                .movie(3, SATURDAY.plusDays(7)).movie(4, SATURDAY.minusDays(1));

        assertEquals(2, person.progress("WEEKEND_5", 5));
    }

    @Test
    void everyMonth_countsMonthsOfOneYearOnly() {
        Person person = new Person();
        for (int month = 1; month <= 11; month++) {
            person.movie(month, LocalDate.of(2025, month, 3));
        }
        person.movie(12, LocalDate.of(2026, 12, 3));
        assertEquals(11, person.progress(EVERY_MONTH, 12));

        person.movie(13, LocalDate.of(2025, 12, 3));
        assertTrue(person.reached(EVERY_MONTH, 12));
    }

    @Test
    void runtime_countsRewatchesAndRespectsLimits() {
        Person person = new Person()
                .entry(new ListedMovie(1, EntryStatus.WATCHED, SATURDAY, null, 1, List.of(), SAVED),
                        facts(1).runtime(180))
                .entry(watched(2, SATURDAY, null), facts(2).runtime(20))
                .entry(watched(3, SATURDAY, null), facts(3).runtime(150));

        assertEquals(8, person.progress("HOURS_24", 24));
        assertTrue(person.reached("LONG_MOVIE", 1));
        assertEquals(2, person.progress("LONG_MOVIES_10", 10));
        assertFalse(person.reached("SHORT_MOVIE", 1));
        assertTrue(person.entry(watched(4, null, null), facts(4).runtime(19)).reached("SHORT_MOVIE", 1));
    }

    @Test
    void release_datesDecadesAndAge() {
        Person person = new Person()
                .entry(watched(1, SATURDAY, null), facts(1).released(LocalDate.of(1926, 12, 25)))
                .entry(watched(2, SATURDAY, null), facts(2).released(LocalDate.of(1926, 12, 26)))
                .entry(watched(3, SATURDAY, null), facts(3).released(LocalDate.of(1985, 7, 3)))
                .entry(watched(4, SATURDAY, null), facts(4).released(LocalDate.of(1990, 1, 1)).cinema(SATURDAY));

        assertEquals(2, person.progress("BEFORE_1930", 5));
        assertEquals(1, person.progress("CENTURY_OLD", 5));
        assertEquals(1, person.progress("EIGHTIES_20", 20));
        assertEquals(1, person.progress("NINETIES_20", 20));
        assertEquals(2, person.progress("EVERY_DECADE", 8));
        assertTrue(person.reached("RELEASE_DAY", 1));
    }

    @Test
    void moodSwings_needThreeDifferentMoviesOnOneDay() {
        Person person = new Person()
                .entry(watched(1, SATURDAY, null), facts(1).genres(COMEDY, ROMANCE))
                .entry(watched(2, SATURDAY, null), facts(2).genres(HORROR))
                .entry(watched(3, SATURDAY.plusDays(1), null), facts(3).genres(ROMANCE));
        assertFalse(person.reached(MOOD_SWINGS, 1));

        person.entry(watched(4, SATURDAY, null), facts(4).genres(ROMANCE));
        assertTrue(person.reached(MOOD_SWINGS, 1));
    }

    @Test
    void collection_allReleasedParts_usesRealNumberOfParts() {
        Person person = new Person().collection(new CollectionFacts(2344, "Matrix", List.of(1L, 2L, 3L, 4L, 5L)))
                .movie(1, null).movie(2, null).movie(3, null).movie(4, null);
        assertFalse(person.reached("MATRIX", 4));

        person.movie(5, null);
        assertTrue(person.reached("MATRIX", 4));
        assertEquals(1, person.progress("COLLECTIONS_5", 5));
    }

    @Test
    void spiderMan_needsAllNineMoviesAndIgnoresOthers() {
        // Letzter Film: „Across the Spider-Verse“, zählt nicht
        Person person = new Person().movie(557, null).movie(558, null).movie(559, null).movie(1930, null)
                .movie(102_382, null).movie(315_635, null).movie(429_617, null).movie(634_649, null)
                .movie(569_094, null);
        assertEquals(8, person.progress("SPIDER_MAN", 9));

        assertTrue(person.movie(324_857, null).reached("SPIDER_MAN", 9));
    }

    @Test
    void middleEarth_needsBothSeries() {
        Person person = new Person().collection(new CollectionFacts(119, "Ringe", List.of(1L, 2L, 3L)))
                .movie(1, null).movie(2, null).movie(3, null);
        assertTrue(person.reached("LORD_OF_THE_RINGS", 3));
        assertEquals(3, person.progress(MIDDLE_EARTH, 6));

        person.collection(new CollectionFacts(121_938, "Hobbit", List.of(4L, 5L, 6L)))
                .movie(4, null).movie(5, null).movie(6, null);
        assertTrue(person.reached(MIDDLE_EARTH, 6));
    }

    @Test
    void wrongOrder_secondPartFirst_butNotAfterRewatch() {
        CollectionFacts series = new CollectionFacts(7, "Reihe", List.of(1L, 2L));

        assertTrue(new Person().collection(series).movie(2, SATURDAY).movie(1, SATURDAY.plusDays(1))
                .reached(WRONG_ORDER, 1));
        assertFalse(new Person().collection(series).movie(1, SATURDAY).movie(2, SATURDAY.plusDays(1))
                .reached(WRONG_ORDER, 1));
        assertFalse(new Person().collection(series).movie(2, SATURDAY)
                .entry(new ListedMovie(1, EntryStatus.WATCHED, TODAY, null, 1, List.of(), SAVED))
                .reached(WRONG_ORDER, 1));
    }

    @Test
    void seriesInOneDay_countsPartsOfTheSameSeries() {
        Person person = new Person()
                .entry(watched(1, SATURDAY, null), facts(1).collection(7))
                .entry(watched(2, SATURDAY, null), facts(2).collection(7))
                .entry(watched(3, SATURDAY, null), facts(3).collection(8));

        assertEquals(2, person.progress("SERIES_IN_ONE_DAY", 3));
    }

    @Test
    void peopleAndCountries_areCounted() {
        Person person = new Person()
                .entry(watched(1, null, null), facts(1).director(5, true).cast(9).from("fr", "FR", "MA"))
                .entry(watched(2, null, null), facts(2).director(5, true).cast(9).from("de", "DE"))
                .entry(watched(3, null, null), facts(3).director(6, false).cast(8).from("en", "US", "JP", "BR", "AU"));

        assertEquals(2, person.progress("DIRECTOR_5", 5));
        assertEquals(2, person.progress("ACTOR_10", 10));
        assertEquals(2, person.progress("WOMEN_DIRECTORS_10", 10));
        assertEquals(1, person.progress("FOREIGN_LANGUAGE_5", 5));
        assertEquals(7, person.progress("COUNTRIES_10", 10));
        assertTrue(person.reached("SIX_CONTINENTS", 6));
        assertEquals(1, person.progress("GERMAN_10", 10));
    }

    @Test
    void ratings_scaleGemsAndUnpopularMovies() {
        Person person = new Person()
                .entry(watched(1, null, PERFECT), facts(1).votes(8, 99))
                .entry(watched(2, null, "10.0"), facts(2).votes(4.9, 5000))
                .entry(watched(3, null, "8.5"), facts(3).votes(0, 0))
                .entry(watched(4, null, "0"), facts(4).votes(3, 5000));

        assertEquals(2, person.progress("TEN_POINTS_10", 10));
        assertTrue(person.reached("ZERO_POINTS", 1));
        assertEquals(3, person.progress("NINE_RATINGS", 9));
        assertEquals(2, person.progress("HIDDEN_GEM", 5));
        assertEquals(1, person.progress("AGAINST_THE_TIDE", 5));
    }

    @Test
    void groups_foundedSizeAndDebate() {
        Person person = new Person().entry(watched(1, null, PERFECT));
        person.groups = new GroupFacts(3, true, Set.of(2L, 3L));
        assertEquals(3, person.progress("GROUP_OF_5", 5));
        assertTrue(person.reached("GROUP_FOUNDED", 1));
        assertFalse(person.reached("HEATED_DEBATE", 1));

        person.disliked = Set.of(1L);
        assertTrue(person.reached("HEATED_DEBATE", 1));
    }

    @Test
    void specialDays_needTheRightMovie() {
        MovieFactsBuilder horror = facts(1).genres(HORROR);
        assertTrue(new Person().entry(watched(1, LocalDate.of(2026, 10, 31), null), horror).reached("HALLOWEEN", 1));
        assertTrue(new Person().entry(watched(1, LocalDate.of(2026, 11, 13), null), horror).reached("FRIDAY_13", 1));
        assertFalse(new Person().entry(watched(1, LocalDate.of(2026, 10, 13), null), horror).reached("FRIDAY_13", 1));
        assertTrue(new Person().movie(562, LocalDate.of(2026, 12, 24)).reached("DIE_HARD_CHRISTMAS", 1));
        assertFalse(new Person().movie(562, LocalDate.of(2026, 12, 27)).reached("DIE_HARD_CHRISTMAS", 1));
        assertTrue(new Person().movie(137, LocalDate.of(2026, 2, 2)).reached("GROUNDHOG_DAY", 1));
        assertFalse(new Person().movie(138, LocalDate.of(2026, 2, 2)).reached("GROUNDHOG_DAY", 1));
    }

    @Test
    void singleMovies_fightClubTitanicAndAnswer() {
        assertTrue(new Person().entry(watched(550, null, null)).reached("FIGHT_CLUB", 1));
        assertFalse(new Person().entry(watched(550, null, PERFECT)).reached("FIGHT_CLUB", 1));
        assertTrue(new Person().entry(watched(597, null, null)).reached("TITANIC", 1));

        Person person = new Person();
        for (int id = 1; id <= 50; id++) {
            person.movie(id, null);
        }
        assertEquals(41, person.progress(ANSWER_42, 42));
        assertTrue(person.movie(7453, null).reached(ANSWER_42, 42));
    }

    private static ListedMovie watched(long tmdbId, LocalDate day, String rating) {
        return new ListedMovie(tmdbId, EntryStatus.WATCHED, day, rating == null ? null : new BigDecimal(rating), 0,
                List.of(), SAVED);
    }

    private static MovieFactsBuilder facts(long tmdbId) {
        return new MovieFactsBuilder(tmdbId);
    }

    /** Daten einer Person, Schritt für Schritt aufgebaut. */
    private static final class Person {

        private final List<ListedMovie> list = new ArrayList<>();
        private final Map<Long, MovieFacts> movieFacts = new HashMap<>();
        private final Collection<CollectionFacts> collections = new ArrayList<>();
        private GroupFacts groups = GroupFacts.NONE;
        private Set<Long> disliked = Set.of();

        Person movie(long tmdbId, LocalDate day) {
            return entry(watched(tmdbId, day, null));
        }

        Person entry(ListedMovie movie) {
            list.add(movie);
            return this;
        }

        Person entry(ListedMovie movie, MovieFactsBuilder builder) {
            movieFacts.put(movie.tmdbId(), builder.build());
            return entry(movie);
        }

        Person collection(CollectionFacts collection) {
            collections.add(collection);
            return this;
        }

        int progress(String key, int target) {
            return evaluate(key, target).progress();
        }

        boolean reached(String key, int target) {
            return evaluate(key, target).reached();
        }

        private MilestoneRules.Progress evaluate(String key, int target) {
            return SpecialRules.progress(key, target, new MilestoneData(list, movieFacts, List.copyOf(collections),
                    groups, disliked, false, false, TODAY));
        }
    }

    /** Merkmale eines Films, von denen ein Test nur wenige braucht. */
    private static final class MovieFactsBuilder {

        private final long tmdbId;
        private LocalDate releaseDate;
        private Set<LocalDate> cinemaDates = Set.of();
        private Integer runtime;
        private Set<Integer> genreIds = Set.of();
        private Long collectionId;
        private String language;
        private Set<String> countries = Set.of();
        private Set<Long> directorIds = Set.of();
        private boolean directedByWoman;
        private Set<Long> castIds = Set.of();
        private Double voteAverage;
        private Integer voteCount;

        MovieFactsBuilder(long tmdbId) {
            this.tmdbId = tmdbId;
        }

        MovieFactsBuilder released(LocalDate date) {
            releaseDate = date;
            return this;
        }

        MovieFactsBuilder cinema(LocalDate date) {
            cinemaDates = Set.of(date);
            return this;
        }

        MovieFactsBuilder runtime(int minutes) {
            runtime = minutes;
            return this;
        }

        MovieFactsBuilder genres(Integer... ids) {
            genreIds = Set.of(ids);
            return this;
        }

        MovieFactsBuilder collection(long id) {
            collectionId = id;
            return this;
        }

        MovieFactsBuilder director(long id, boolean woman) {
            directorIds = Set.of(id);
            directedByWoman = woman;
            return this;
        }

        MovieFactsBuilder cast(long id) {
            castIds = Set.of(id);
            return this;
        }

        MovieFactsBuilder from(String originalLanguage, String... codes) {
            language = originalLanguage;
            countries = Set.of(codes);
            return this;
        }

        MovieFactsBuilder votes(double average, int count) {
            voteAverage = average;
            voteCount = count;
            return this;
        }

        MovieFacts build() {
            return new MovieFacts(tmdbId, releaseDate, cinemaDates, runtime, genreIds, collectionId, language,
                    countries, directorIds, directedByWoman, castIds, voteAverage, voteCount);
        }
    }
}
