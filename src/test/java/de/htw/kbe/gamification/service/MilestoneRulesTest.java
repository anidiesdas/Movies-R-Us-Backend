package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.entry.dto.WatchedMovie;
import de.htw.kbe.gamification.dto.MilestoneType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class MilestoneRulesTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 17);
    private static final String STAR_WARS = "Star Wars";

    @Test
    void progress_noMovies_everyRuleAtZero() {
        for (MilestoneType type : MilestoneType.values()) {
            MilestoneRules.Progress progress = progress(type, 1, List.of(), List.of(), List.of(), 0);

            assertEquals(0, progress.progress(), type.name());
            assertFalse(progress.reached(), type.name());
        }
    }

    @Test
    void progress_twelveMovies_countsAndCapsAtTarget() {
        List<WatchedMovie> watched = movies(12);

        assertTrue(watched(1, watched).reached());
        assertEquals(1, watched(1, watched).progress());
        assertTrue(watched(10, watched).reached());
        assertEquals(12, watched(50, watched).progress());
        assertEquals(50, watched(50, watched).goal());
    }

    @Test
    void progress_ratedMovies_countsOnlyRatedOnes() {
        List<WatchedMovie> watched = List.of(new WatchedMovie(1, null, true), new WatchedMovie(2, null, false),
                new WatchedMovie(3, DAY, true));

        MilestoneRules.Progress rated = progress(MilestoneType.MOVIES_RATED, 5, watched, List.of(), List.of(), 1);

        assertEquals(2, rated.progress());
        assertFalse(rated.reached());
    }

    @Test
    void progress_moviesFromSixDecades_reachesSixDecades() {
        int[] years = {1955, 1959, 1968, 1977, 1985, 1994, 2014};
        List<MovieFacts> facts = LongStream.range(0, years.length)
                .mapToObj(id -> new MovieFacts(id, years[(int) id], Set.of(), null, null)).toList();

        MilestoneRules.Progress decades = progress(MilestoneType.DECADES_WATCHED, 6, movies(years.length), facts,
                List.of(), 1);

        assertEquals(6, decades.progress());
        assertTrue(decades.reached());
    }

    @Test
    void progress_moviesWithoutYear_doNotCountAsDecade() {
        List<WatchedMovie> watched = List.of(new WatchedMovie(1, null, false));
        List<MovieFacts> facts = List.of(new MovieFacts(1, null, Set.of(18), null, null));

        assertEquals(0, progress(MilestoneType.DECADES_WATCHED, 6, watched, facts, List.of(), 1).progress());
        assertEquals(1, progress(MilestoneType.GENRES_WATCHED, 10, watched, facts, List.of(), 1).progress());
    }

    @Test
    void progress_genresOverSeveralMovies_countsEachGenreOnce() {
        List<MovieFacts> facts = List.of(
                new MovieFacts(1, 2000, Set.of(12, 18, 878), null, null),
                new MovieFacts(2, 2001, Set.of(18, 35), null, null));

        assertEquals(4, progress(MilestoneType.GENRES_WATCHED, 10, movies(2), facts, List.of(), 1).progress());
    }

    @Test
    void progress_threeMoviesOnOneDay_isMarathon() {
        List<WatchedMovie> watched = List.of(
                new WatchedMovie(1, DAY, false), new WatchedMovie(2, DAY, false), new WatchedMovie(3, DAY, false),
                new WatchedMovie(4, DAY.minusDays(1), false));

        assertTrue(progress(MilestoneType.MOVIES_ON_ONE_DAY, 3, watched, List.of(), List.of(), 1).reached());
    }

    @Test
    void progress_twoMoviesPerDayAndUndated_isNoMarathon() {
        List<WatchedMovie> watched = List.of(
                new WatchedMovie(1, DAY, false), new WatchedMovie(2, DAY, false),
                new WatchedMovie(3, null, false), new WatchedMovie(4, null, false));

        MilestoneRules.Progress marathon = progress(MilestoneType.MOVIES_ON_ONE_DAY, 3, watched, List.of(),
                List.of(), 1);

        assertEquals(2, marathon.progress());
        assertFalse(marathon.reached());
    }

    @Test
    void progress_allReleasedPartsOfCollection_completesIt() {
        List<WatchedMovie> watched = List.of(new WatchedMovie(11, null, false), new WatchedMovie(1891, null, false));
        CollectionFacts starWars = new CollectionFacts(10, STAR_WARS, Set.of(11L, 1891L));

        MilestoneRules.Progress complete = progress(MilestoneType.COLLECTIONS_COMPLETED, 1, watched, List.of(),
                List.of(starWars), 1);

        assertTrue(complete.reached());
        assertEquals(STAR_WARS, complete.detail());
    }

    @Test
    void progress_severalCollections_showsTheFurthestOne() {
        List<WatchedMovie> watched = List.of(
                new WatchedMovie(1, null, false), new WatchedMovie(4, null, false), new WatchedMovie(5, null, false));
        CollectionFacts ironMan = new CollectionFacts(1, "Iron Man", Set.of(1L, 2L, 3L));
        CollectionFacts avengers = new CollectionFacts(2, "Avengers", Set.of(4L, 5L, 6L, 7L));

        MilestoneRules.Progress best = progress(MilestoneType.COLLECTIONS_COMPLETED, 1, watched, List.of(),
                List.of(ironMan, avengers), 1);

        assertEquals("Avengers", best.detail());
        assertEquals(2, best.progress());
        assertEquals(4, best.goal());
    }

    @Test
    void progress_twoCollectionsAsTarget_countsCompleteCollections() {
        List<WatchedMovie> watched = movies(4);
        CollectionFacts first = new CollectionFacts(1, STAR_WARS, Set.of(1L, 2L));
        CollectionFacts second = new CollectionFacts(2, "Matrix", Set.of(3L, 5L));

        MilestoneRules.Progress progress = progress(MilestoneType.COLLECTIONS_COMPLETED, 2, watched, List.of(),
                List.of(first, second), 1);

        assertEquals(1, progress.progress());
        assertEquals(2, progress.goal());
        assertNull(progress.detail());
    }

    @Test
    void progress_collectionWithOneReleasedPart_doesNotCount() {
        List<WatchedMovie> watched = movies(1);
        CollectionFacts single = new CollectionFacts(1, "Neu", Set.of(1L));

        MilestoneRules.Progress complete = progress(MilestoneType.COLLECTIONS_COMPLETED, 1, watched, List.of(),
                List.of(single), 1);

        assertFalse(complete.reached());
        assertNull(complete.detail());
    }

    @Test
    void progress_level_comparesCurrentLevelWithTarget() {
        assertTrue(progress(MilestoneType.LEVEL_REACHED, 5, List.of(), List.of(), List.of(), 7).reached());
        assertEquals(4, progress(MilestoneType.LEVEL_REACHED, 5, List.of(), List.of(), List.of(), 4).progress());
    }

    @Test
    void progress_ruleNotAvailableYet_staysAtZero() {
        MilestoneRules.Progress quiz = progress(MilestoneType.QUIZZES_WON, 1, movies(20), List.of(), List.of(), 50);

        assertFalse(MilestoneType.QUIZZES_WON.available());
        assertEquals(0, quiz.progress());
    }

    private static MilestoneRules.Progress watched(int target, List<WatchedMovie> watched) {
        return progress(MilestoneType.MOVIES_WATCHED, target, watched, List.of(), List.of(), 1);
    }

    private static MilestoneRules.Progress progress(MilestoneType type, int target, Collection<WatchedMovie> watched,
            Collection<MovieFacts> facts, Collection<CollectionFacts> collections, int level) {
        return MilestoneRules.progress(type, target, MilestoneRules.stats(watched, facts, collections, level));
    }

    private static List<WatchedMovie> movies(int count) {
        return LongStream.rangeClosed(1, count).mapToObj(id -> new WatchedMovie(id, null, false)).toList();
    }
}
