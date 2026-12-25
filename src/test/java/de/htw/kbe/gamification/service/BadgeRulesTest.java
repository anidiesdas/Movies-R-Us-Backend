package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.entry.dto.WatchedMovie;
import de.htw.kbe.gamification.dto.BadgeKey;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class BadgeRulesTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 17);

    @Test
    void evaluate_noMovies_everythingAtZero() {
        Map<BadgeKey, BadgeRules.Progress> result = BadgeRules.evaluate(List.of(), List.of(), List.of());

        assertEquals(BadgeKey.values().length, result.size());
        result.values().forEach(progress -> assertEquals(0, progress.progress()));
        assertFalse(result.get(BadgeKey.FIRST_MOVIE).reached());
    }

    @Test
    void evaluate_twelveMovies_countsAndCapsAtGoal() {
        List<WatchedMovie> watched = LongStream.rangeClosed(1, 12).mapToObj(id -> new WatchedMovie(id, null)).toList();

        Map<BadgeKey, BadgeRules.Progress> result = BadgeRules.evaluate(watched, List.of(), List.of());

        assertTrue(result.get(BadgeKey.FIRST_MOVIE).reached());
        assertEquals(1, result.get(BadgeKey.FIRST_MOVIE).progress());
        assertTrue(result.get(BadgeKey.MOVIES_10).reached());
        assertEquals(12, result.get(BadgeKey.MOVIES_50).progress());
        assertEquals(50, result.get(BadgeKey.MOVIES_50).goal());
    }

    @Test
    void evaluate_moviesFromSixDecades_reachesSixDecades() {
        int[] years = {1955, 1959, 1968, 1977, 1985, 1994, 2014};
        List<WatchedMovie> watched = LongStream.range(0, years.length)
                .mapToObj(id -> new WatchedMovie(id, null)).toList();
        List<MovieFacts> facts = LongStream.range(0, years.length)
                .mapToObj(id -> new MovieFacts(id, years[(int) id], Set.of(), null)).toList();

        BadgeRules.Progress decades = BadgeRules.evaluate(watched, facts, List.of()).get(BadgeKey.SIX_DECADES);

        assertEquals(6, decades.progress());
        assertTrue(decades.reached());
    }

    @Test
    void evaluate_moviesWithoutYear_doNotCountAsDecade() {
        List<WatchedMovie> watched = List.of(new WatchedMovie(1, null));
        List<MovieFacts> facts = List.of(new MovieFacts(1, null, Set.of(18), null));

        Map<BadgeKey, BadgeRules.Progress> result = BadgeRules.evaluate(watched, facts, List.of());

        assertEquals(0, result.get(BadgeKey.SIX_DECADES).progress());
        assertEquals(1, result.get(BadgeKey.TEN_GENRES).progress());
    }

    @Test
    void evaluate_genresOverSeveralMovies_countsEachGenreOnce() {
        List<WatchedMovie> watched = List.of(new WatchedMovie(1, null), new WatchedMovie(2, null));
        List<MovieFacts> facts = List.of(
                new MovieFacts(1, 2000, Set.of(12, 18, 878), null),
                new MovieFacts(2, 2001, Set.of(18, 35), null));

        assertEquals(4, BadgeRules.evaluate(watched, facts, List.of()).get(BadgeKey.TEN_GENRES).progress());
    }

    @Test
    void evaluate_threeMoviesOnOneDay_isMarathon() {
        List<WatchedMovie> watched = List.of(
                new WatchedMovie(1, DAY), new WatchedMovie(2, DAY), new WatchedMovie(3, DAY),
                new WatchedMovie(4, DAY.minusDays(1)));

        assertTrue(BadgeRules.evaluate(watched, List.of(), List.of()).get(BadgeKey.MARATHON).reached());
    }

    @Test
    void evaluate_twoMoviesPerDayAndUndated_isNoMarathon() {
        List<WatchedMovie> watched = List.of(
                new WatchedMovie(1, DAY), new WatchedMovie(2, DAY),
                new WatchedMovie(3, null), new WatchedMovie(4, null), new WatchedMovie(5, null));

        BadgeRules.Progress marathon = BadgeRules.evaluate(watched, List.of(), List.of()).get(BadgeKey.MARATHON);

        assertEquals(2, marathon.progress());
        assertFalse(marathon.reached());
    }

    @Test
    void evaluate_allReleasedPartsOfCollection_completesIt() {
        List<WatchedMovie> watched = List.of(new WatchedMovie(11, null), new WatchedMovie(1891, null));
        CollectionFacts starWars = new CollectionFacts(10, "Star Wars", Set.of(11L, 1891L));

        BadgeRules.Progress complete = BadgeRules.evaluate(watched, List.of(), List.of(starWars))
                .get(BadgeKey.COLLECTION_COMPLETE);

        assertTrue(complete.reached());
        assertEquals("Star Wars", complete.detail());
    }

    @Test
    void evaluate_severalCollections_showsTheFurthestOne() {
        List<WatchedMovie> watched = List.of(
                new WatchedMovie(1, null), new WatchedMovie(4, null), new WatchedMovie(5, null));
        CollectionFacts ironMan = new CollectionFacts(1, "Iron Man", Set.of(1L, 2L, 3L));
        CollectionFacts avengers = new CollectionFacts(2, "Avengers", Set.of(4L, 5L, 6L, 7L));

        BadgeRules.Progress best = BadgeRules.evaluate(watched, List.of(), List.of(ironMan, avengers))
                .get(BadgeKey.COLLECTION_COMPLETE);

        assertEquals("Avengers", best.detail());
        assertEquals(2, best.progress());
        assertEquals(4, best.goal());
    }

    @Test
    void evaluate_collectionWithOneReleasedPart_doesNotCount() {
        List<WatchedMovie> watched = List.of(new WatchedMovie(1, null));
        CollectionFacts single = new CollectionFacts(1, "Neu", Set.of(1L));

        BadgeRules.Progress complete = BadgeRules.evaluate(watched, List.of(), List.of(single))
                .get(BadgeKey.COLLECTION_COMPLETE);

        assertFalse(complete.reached());
        assertNull(complete.detail());
    }
}
