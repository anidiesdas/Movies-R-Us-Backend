package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import de.htw.kbe.gamification.dto.ProgressResponse;
import de.htw.kbe.gamification.dto.World;
import org.junit.jupiter.api.Test;

class XpServiceTest {

    private static final LevelCurve CURVE = new LevelCurve(50, 1.05, 100);

    @Test
    void progressFor_inFirstWorld_returnsCinemaHallAndNextLevel() {
        ProgressResponse progress = XpService.progressFor(240, CURVE);

        assertEquals(5, progress.level());
        assertEquals(216, progress.levelXp());
        assertEquals(277L, progress.nextLevelXp());
        assertEquals(World.CINEMA_HALL, progress.world());
        assertEquals(1, progress.worldNumber());
        assertEquals(5, progress.fieldInWorld());
    }

    @Test
    void progressFor_atLevelEleven_startsSecondWorld() {
        ProgressResponse progress = XpService.progressFor(CURVE.xpFor(11), CURVE);

        assertEquals(World.DRIVE_IN, progress.world());
        assertEquals("Autokino", progress.worldName());
        assertEquals(1, progress.fieldInWorld());
    }

    @Test
    void progressFor_atMaxLevel_hasNoNextLevel() {
        ProgressResponse progress = XpService.progressFor(CURVE.xpFor(CURVE.maxLevel()), CURVE);

        assertNull(progress.nextLevelXp());
        assertEquals(World.OSCAR_GALA, progress.world());
        assertEquals(10, progress.fieldInWorld());
    }
}
