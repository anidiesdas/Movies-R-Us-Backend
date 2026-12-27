package de.htw.kbe.discovery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.entry.dto.EntryFacts;
import de.htw.kbe.entry.dto.EntryStatus;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TasteProfileServiceTest {

    private static final double DELTA = 1e-9;
    private static final MoviesRusConfig.Taste TASTE = new Defaults();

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
        assertEquals(0.5, TasteProfileService.value(entry(EntryStatus.WATCHLIST), TASTE), DELTA);
    }

    @Test
    void value_dropped_countsMinusHalf() {
        assertEquals(-0.5, TasteProfileService.value(entry(EntryStatus.DROPPED), TASTE), DELTA);
    }

    private static EntryFacts watched(String points, int rewatches) {
        return new EntryFacts(1L, EntryStatus.WATCHED, points == null ? null : new BigDecimal(points), null,
                rewatches, Instant.EPOCH);
    }

    private static EntryFacts entry(EntryStatus status) {
        return new EntryFacts(1L, status, null, null, 0, Instant.EPOCH);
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
        public double dropped() {
            return -0.5;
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
