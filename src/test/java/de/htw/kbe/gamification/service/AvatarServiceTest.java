package de.htw.kbe.gamification.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.dto.MilestoneType;
import de.htw.kbe.gamification.dto.Rarity;
import de.htw.kbe.gamification.dto.UnlockType;
import de.htw.kbe.gamification.entity.Cosmetic;
import de.htw.kbe.gamification.entity.Milestone;
import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AvatarServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-25T12:00:00Z");
    private static final String LEVEL_5 = "LEVEL_5";

    @Test
    void unlocked_milestoneNotLinked_isAlwaysLocked() {
        assertFalse(AvatarService.unlocked(cosmetic(null), 100, Set.of(LEVEL_5)));
    }

    @Test
    void unlocked_linkedToLevel_isFreeFromThatLevel() {
        Cosmetic linked = cosmetic(level5());

        assertFalse(AvatarService.unlocked(linked, 4, Set.of()));
        assertTrue(AvatarService.unlocked(linked, 5, Set.of()));
        assertTrue(AvatarService.unlocked(linked, 1, Set.of(LEVEL_5)));
    }

    private static Cosmetic cosmetic(Milestone milestone) {
        Cosmetic cosmetic = new Cosmetic("hand_test", CosmeticCategory.HAND_ITEM, 10, NOW);
        cosmetic.update(Rarity.COMMON, UnlockType.MILESTONE, milestone, "Test", "Test", true, NOW);
        return cosmetic;
    }

    private static Milestone level5() {
        Milestone milestone = new Milestone(LEVEL_5, 10, NOW);
        milestone.update(MilestoneType.LEVEL_REACHED, 5, null, null, null, true, NOW);
        return milestone;
    }
}
