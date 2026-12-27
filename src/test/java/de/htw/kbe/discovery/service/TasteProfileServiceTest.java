package de.htw.kbe.discovery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.htw.kbe.catalog.dto.MovieFeatures;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.discovery.dto.TasteCategory;
import de.htw.kbe.discovery.dto.TasteProfileResponse;
import de.htw.kbe.discovery.entity.TasteProfile;
import de.htw.kbe.discovery.repository.TasteProfileRepository;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.ListedMovie;
import de.htw.kbe.entry.service.EntryService;
import de.htw.kbe.user.service.UserService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TasteProfileServiceTest {

    private static final double DELTA = 1e-9;
    private static final long USER_ID = 7L;
    private static final long CACHED_ID = 1L;
    private static final long MISSING_ID = 2L;
    private static final Instant NOW = Instant.parse("2026-12-27T12:00:00Z");
    private static final String SCI_FI = "878";
    private static final MoviesRusConfig.Taste TASTE = new Defaults();
    private static final MovieFeatures SPACE = new MovieFeatures(CACHED_ID, 2014,
            List.of(new MovieFeatures.Feature(878, "Science Fiction")), List.of(), List.of(), List.of());

    private EntryService entries;
    private UserService users;
    private TasteProfileRepository profiles;
    private TasteProfile stored;
    private TasteProfileService service;

    @BeforeEach
    void setUp() {
        users = mock(UserService.class);
        entries = mock(EntryService.class);
        profiles = mock(TasteProfileRepository.class);
        MoviesRusConfig config = mock(MoviesRusConfig.class);
        when(config.taste()).thenReturn(TASTE);
        when(config.timeZone()).thenReturn("Europe/Berlin");
        stored = new TasteProfile(USER_ID, NOW);
        when(profiles.findByUser(USER_ID)).thenReturn(Optional.of(stored));
        CatalogService catalog = mock(CatalogService.class);
        when(catalog.movieFeatures(anyCollection(), anyInt(), anyInt())).thenReturn(List.of(SPACE));
        service = new TasteProfileService(users, entries, catalog, profiles, config, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void profile_deletedAccount_throwsNotFoundAndStoresNothing() {
        doThrow(new ResourceNotFoundException("Dieses Konto gibt es nicht.")).when(users).requireExisting(USER_ID);

        assertThrows(ResourceNotFoundException.class, () -> service.profile(USER_ID));

        verify(profiles, never()).insertIfMissing(anyLong(), any(Instant.class));
    }

    @Test
    void value_ratedTenPoints_countsPlusOne() {
        assertEquals(1.0, TasteProfileService.value(watched("10", 0), TASTE), DELTA);
    }

    @Test
    void value_ratedZeroPoints_countsMinusOne() {
        assertEquals(-1.0, TasteProfileService.value(watched("0", 0), TASTE), DELTA);
    }

    @Test
    void value_ratedFivePoints_isNeutral() {
        assertEquals(0.0, TasteProfileService.value(watched("5", 0), TASTE), DELTA);
    }

    @Test
    void value_watchedWithoutRating_countsPointThree() {
        assertEquals(0.3, TasteProfileService.value(watched(null, 0), TASTE), DELTA);
    }

    @Test
    void value_eachRewatch_addsOneQuarter() {
        assertEquals(1.1, TasteProfileService.value(watched("8", 2), TASTE), DELTA);
        assertEquals(0.55, TasteProfileService.value(watched(null, 1), TASTE), DELTA);
    }

    @Test
    void value_moreThanFourRewatches_countFour() {
        assertEquals(1.3, TasteProfileService.value(watched(null, 9), TASTE), DELTA);
    }

    @Test
    void value_watchlist_countsPlusHalf() {
        assertEquals(0.5, TasteProfileService.value(entry(CACHED_ID, EntryStatus.WATCHLIST, NOW), TASTE), DELTA);
    }

    @Test
    void value_dropped_countsNothing() {
        assertEquals(0, TasteProfileService.value(entry(CACHED_ID, EntryStatus.DROPPED, NOW), TASTE), DELTA);
    }

    @Test
    void profile_droppedMovie_isIgnoredEverywhere() {
        when(entries.listedMovies(USER_ID)).thenReturn(List.of(entry(CACHED_ID, EntryStatus.DROPPED, NOW)));

        TasteProfileResponse response = service.profile(USER_ID);

        assertEquals(new TasteProfileResponse.Basis(0, 0, 0), response.basedOn());
        assertTrue(response.genres().isEmpty());
    }

    @Test
    void profile_movieNotInCache_isSkippedButCounted() {
        when(entries.listedMovies(USER_ID)).thenReturn(List.of(
                entry(CACHED_ID, EntryStatus.WATCHLIST, NOW),
                entry(MISSING_ID, EntryStatus.WATCHLIST, NOW)));

        TasteProfileResponse response = service.profile(USER_ID);

        assertEquals(1, response.genres().size());
        assertEquals(0.5, response.genres().get(0).weight(), DELTA);
        assertEquals(2, response.basedOn().watchlist());
        assertEquals(0.5, stored.getWeights().get(TasteCategory.GENRE).get(SCI_FI).weight(), DELTA);
    }

    @Test
    void profile_withoutWatchedOn_agesFromCreatedAt() {
        Instant halfLifeAgo = NOW.minus(TASTE.halfLifeDays(), ChronoUnit.DAYS);
        when(entries.listedMovies(USER_ID)).thenReturn(List.of(entry(CACHED_ID, EntryStatus.WATCHLIST, halfLifeAgo)));

        TasteProfileResponse response = service.profile(USER_ID);

        assertEquals(0.25, response.genres().get(0).weight(), DELTA);
    }

    @Test
    void profile_watchedOn_winsOverCreatedAt() {
        LocalDate halfLifeAgo = LocalDate.of(2026, 12, 27).minusDays(TASTE.halfLifeDays());
        when(entries.listedMovies(USER_ID)).thenReturn(List.of(new ListedMovie(CACHED_ID, EntryStatus.WATCHED,
                halfLifeAgo, BigDecimal.TEN, 0, List.of(), NOW)));

        TasteProfileResponse response = service.profile(USER_ID);

        assertEquals(0.5, response.genres().get(0).weight(), DELTA);
    }

    @Test
    void profile_firstTime_createsRowBeforeLoading() {
        when(entries.listedMovies(USER_ID)).thenReturn(List.of());

        TasteProfileResponse response = service.profile(USER_ID);

        verify(profiles).insertIfMissing(USER_ID, NOW);
        assertTrue(response.genres().isEmpty());
        assertEquals(NOW, stored.getUpdatedAt());
    }

    private static ListedMovie watched(String points, int rewatches) {
        return new ListedMovie(CACHED_ID, EntryStatus.WATCHED, null, points == null ? null : new BigDecimal(points),
                rewatches, List.of(), NOW);
    }

    private static ListedMovie entry(long tmdbId, EntryStatus status, Instant createdAt) {
        return new ListedMovie(tmdbId, status, null, null, 0, List.of(), createdAt);
    }

    /** Die Standardwerte aus {@code application.properties}. */
    private static final class Defaults implements MoviesRusConfig.Taste {

        @Override
        public int halfLifeDays() {
            return 180;
        }

        @Override
        public double ratingNeutral() {
            return 5;
        }

        @Override
        public double ratingDivisor() {
            return 5;
        }

        @Override
        public double watchedUnrated() {
            return 0.3;
        }

        @Override
        public double rewatchBonus() {
            return 0.25;
        }

        @Override
        public int maxRewatches() {
            return 4;
        }

        @Override
        public double watchlist() {
            return 0.5;
        }

        @Override
        public int keywordsPerMovie() {
            return 10;
        }

        @Override
        public int castPerMovie() {
            return 3;
        }
    }
}
