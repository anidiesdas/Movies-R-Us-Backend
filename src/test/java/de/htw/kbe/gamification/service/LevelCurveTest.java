package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class LevelCurveTest {

    private static final LevelCurve CURVE = new LevelCurve(50, 1.05, 100);

    @Test
    void xpFor_withKnownLevels_matchesTable() {
        assertEquals(0, CURVE.xpFor(1));
        assertEquals(50, CURVE.xpFor(2));
        assertEquals(216, CURVE.xpFor(5));
        assertEquals(552, CURVE.xpFor(10));
        assertEquals(124240, CURVE.xpFor(100));
    }

    @Test
    void costAfter_everyLevel_isHigherThanBefore() {
        for (int level = 2; level < CURVE.maxLevel(); level++) {
            assertTrue(CURVE.costAfter(level) > CURVE.costAfter(level - 1), "Level " + level);
        }
    }

    @Test
    void levelOf_atEveryThreshold_reachesLevelExactly() {
        for (int level = 2; level <= CURVE.maxLevel(); level++) {
            assertEquals(level, CURVE.levelOf(CURVE.xpFor(level)));
            assertEquals(level - 1, CURVE.levelOf(CURVE.xpFor(level) - 1));
        }
    }

    @Test
    void levelOf_withHugeXp_stopsAtMaxLevel() {
        assertEquals(CURVE.maxLevel(), CURVE.levelOf(Long.MAX_VALUE / 2));
    }

    @Test
    void documentation_listsEveryThreshold() throws IOException {
        List<String> lines = Files.readAllLines(Path.of("docs/level.md"));

        for (int level = 1; level < CURVE.maxLevel(); level++) {
            String row = String.format(Locale.GERMANY, "| %d | %,d | %,d |", level, CURVE.xpFor(level),
                    CURVE.costAfter(level));
            assertTrue(lines.contains(row), row);
        }
    }
}
