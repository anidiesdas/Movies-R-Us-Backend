package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import de.htw.kbe.gamification.dto.ProgressResponse;
import de.htw.kbe.gamification.dto.World;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class XpServiceTest {

    private static final int STEP = 50;
    private static final int MAX_LEVEL = 100;

    @Test
    void xpForLevel_withKnownLevels_matchesFormula() {
        assertEquals(0, XpService.xpForLevel(1, STEP));
        assertEquals(100, XpService.xpForLevel(2, STEP));
        assertEquals(1000, XpService.xpForLevel(5, STEP));
        assertEquals(4500, XpService.xpForLevel(10, STEP));
    }

    @Test
    void levelFor_atThresholds_reachesLevelExactly() {
        assertEquals(1, XpService.levelFor(0, STEP, MAX_LEVEL));
        assertEquals(1, XpService.levelFor(99, STEP, MAX_LEVEL));
        assertEquals(2, XpService.levelFor(100, STEP, MAX_LEVEL));
        assertEquals(5, XpService.levelFor(1000, STEP, MAX_LEVEL));
    }

    @Test
    void levelFor_withHugeXp_stopsAtMaxLevel() {
        assertEquals(MAX_LEVEL, XpService.levelFor(Long.MAX_VALUE / 2, STEP, MAX_LEVEL));
    }

    @Test
    void progressFor_inFirstWorld_returnsCinemaHallAndNextLevel() {
        ProgressResponse progress = XpService.progressFor(1240, STEP, MAX_LEVEL);

        assertEquals(5, progress.level());
        assertEquals(1000, progress.levelXp());
        assertEquals(1500L, progress.nextLevelXp());
        assertEquals(World.CINEMA_HALL, progress.world());
        assertEquals(1, progress.worldNumber());
        assertEquals(5, progress.fieldInWorld());
    }

    @Test
    void progressFor_atLevelEleven_startsSecondWorld() {
        ProgressResponse progress = XpService.progressFor(XpService.xpForLevel(11, STEP), STEP, MAX_LEVEL);

        assertEquals(World.DRIVE_IN, progress.world());
        assertEquals("Autokino", progress.worldName());
        assertEquals(1, progress.fieldInWorld());
    }

    @Test
    void progressFor_atMaxLevel_hasNoNextLevel() {
        ProgressResponse progress = XpService.progressFor(XpService.xpForLevel(MAX_LEVEL, STEP), STEP, MAX_LEVEL);

        assertNull(progress.nextLevelXp());
        assertEquals(World.OSCAR_GALA, progress.world());
        assertEquals(10, progress.fieldInWorld());
    }

    @Test
    void progressFor_everyTenLevels_entersTheNextWorldInTheAgreedOrder() {
        List<String> names = new ArrayList<>();
        for (int level = 1; level <= MAX_LEVEL; level += World.LEVELS_PER_WORLD) {
            ProgressResponse progress = XpService.progressFor(XpService.xpForLevel(level, STEP), STEP, MAX_LEVEL);
            assertEquals(1, progress.fieldInWorld());
            assertEquals(level / World.LEVELS_PER_WORLD + 1, progress.worldNumber());
            names.add(progress.worldName());
        }

        assertEquals(List.of("Kinosaal", "Autokino", "Filmstudio", "Filmfestival", "Walk of Fame", "Sci-Fi-Station",
                "Gruselschloss", "Western-Stadt", "Animationswelt", "Oscar-Gala"), names);
    }

    @Test
    void xpForLevel_everyLevel_matchesFormulaAndThreshold() {
        for (int level = 1; level <= MAX_LEVEL; level++) {
            assertEquals(50L * level * (level - 1), XpService.xpForLevel(level, STEP), "Level " + level);
            assertEquals(level, XpService.levelFor(XpService.xpForLevel(level, STEP), STEP, MAX_LEVEL));
            if (level > 1) {
                assertEquals(level - 1, XpService.levelFor(XpService.xpForLevel(level, STEP) - 1, STEP, MAX_LEVEL));
            }
        }
    }
}
