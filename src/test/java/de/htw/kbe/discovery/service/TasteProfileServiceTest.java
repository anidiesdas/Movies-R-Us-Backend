package de.htw.kbe.discovery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.entry.dto.EntryFacts;
import de.htw.kbe.entry.dto.EntryStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Beitrag eines Eintrags zum Geschmacksprofil mit den genauen Zahlen aus CLAUDE.md („Geschmacksprofil zuerst aus
 * der Filmliste“): Bewertung {@code (Sterne − 3) / 2}, gesehen ohne Bewertung {@code +0,3}, je erneutem Sehen
 * {@code +0,25} (höchstens 4), Watchlist {@code +0,5}, abgebrochen {@code −0,5}.
 */
class TasteProfileServiceTest {

    private static final double DELTA = 1e-9;
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);
    private static final Instant CREATED = Instant.parse("2026-12-01T18:00:00Z");

    private MoviesRusConfig.Taste taste;

    @BeforeEach
    void setUp() {
        taste = mock(MoviesRusConfig.Taste.class);
        when(taste.watchedUnrated()).thenReturn(0.3);
        when(taste.rewatchBonus()).thenReturn(0.25);
        when(taste.maxRewatches()).thenReturn(4);
        when(taste.watchlist()).thenReturn(0.5);
        when(taste.dropped()).thenReturn(-0.5);
    }

    @Test
    void value_ratedMovies_followStarsMinusThreeHalved() {
        assertEquals(1.0, value(EntryStatus.WATCHED, "5", 0), DELTA);
        assertEquals(0.25, value(EntryStatus.WATCHED, "3.5", 0), DELTA);
        assertEquals(0.0, value(EntryStatus.WATCHED, "3", 0), DELTA);
        assertEquals(-1.25, value(EntryStatus.WATCHED, "0.5", 0), DELTA);
    }

    @Test
    void value_watchedWithoutRating_countsPointThree() {
        assertEquals(0.3, value(EntryStatus.WATCHED, null, 0), DELTA);
    }

    @Test
    void value_rewatches_addQuarterEachUpToFour() {
        assertEquals(0.3 + 0.25, value(EntryStatus.WATCHED, null, 1), DELTA);
        assertEquals(1.0 + 1.0, value(EntryStatus.WATCHED, "5", 4), DELTA);
        assertEquals(1.0 + 1.0, value(EntryStatus.WATCHED, "5", 9), DELTA);
    }

    @Test
    void value_watchlistAndDropped_countHalfUpAndDown() {
        assertEquals(0.5, value(EntryStatus.WATCHLIST, null, 0), DELTA);
        assertEquals(-0.5, value(EntryStatus.DROPPED, null, 0), DELTA);
    }

    private double value(EntryStatus status, String rating, int rewatches) {
        EntryFacts facts = new EntryFacts(1L, status, rating == null ? null : new BigDecimal(rating), DAY, rewatches,
                CREATED);
        return TasteProfileService.value(facts, taste);
    }
}
