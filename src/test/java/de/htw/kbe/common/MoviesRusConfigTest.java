package de.htw.kbe.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import de.htw.kbe.common.config.MoviesRusConfig;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Duration;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;

/**
 * Die Standardwerte aus CLAUDE.md, Abschnitt „Standardwerte“ und „Entscheidungen während der Umsetzung“, stehen
 * genau so in {@code application.properties}.
 */
@QuarkusTest
class MoviesRusConfigTest {

    private static final double DELTA = 1e-9;

    @Inject
    MoviesRusConfig config;

    @Test
    void config_withoutEnvironment_usesDefaults() {
        assertEquals("http://localhost:5173", config.publicUrl());
        assertEquals(12, config.auth().bcryptCost());
        assertEquals("DE", config.tmdb().defaultRegion());
        assertFalse(config.ai().enabled());
        assertFalse(config.notification().enabled());
        assertEquals("Europe/Berlin", config.timeZone());
    }

    @Test
    void config_auth_matchesStandardValues() {
        MoviesRusConfig.Auth auth = config.auth();

        assertEquals(60, auth.accessTokenMinutes());
        assertEquals(14, auth.refreshTokenDays());
        assertEquals(12, auth.bcryptCost());
        assertEquals(5, auth.maxFailedLogins());
        assertEquals(15, auth.lockMinutes());
        assertEquals(30, auth.refreshReuseGraceSeconds());
    }

    @Test
    void config_xpAndLevel_matchStandardValues() {
        MoviesRusConfig.Xp xp = config.xp();

        assertEquals(10, xp.entryWatched());
        assertEquals(5, xp.entryRated());
        assertEquals(2, xp.entryRewatched());
        assertEquals(25, xp.avatarCreated());
        assertEquals(25, xp.badgeEarned());
        assertEquals(50, xp.levelStep());
        assertEquals(100, xp.maxLevel());
    }

    @Test
    void config_tasteProfile_matchesDecisions() {
        MoviesRusConfig.Taste taste = config.taste();

        assertEquals(180, taste.halfLifeDays());
        assertEquals(0.3, taste.watchedUnrated(), DELTA);
        assertEquals(0.25, taste.rewatchBonus(), DELTA);
        assertEquals(4, taste.maxRewatches());
        assertEquals(0.5, taste.watchlist(), DELTA);
        assertEquals(-0.5, taste.dropped(), DELTA);
        assertEquals(10, taste.keywordsPerMovie());
        assertEquals(3, taste.castPerMovie());
    }

    @Test
    void config_groupsEntriesAndAvatar_matchDecisions() {
        assertEquals(8, config.group().inviteCodeLength());
        assertEquals(20, config.entry().pageSize());
        assertEquals(100, config.entry().maxPageSize());
        assertEquals(20, config.avatar().maxLooks());
    }

    @Test
    void config_tmdbCaches_matchStandardValues() {
        assertEquals(7, config.tmdb().detailsMaxAgeDays());
        assertEquals(Duration.ofHours(1), cache("tmdb-search"));
        assertEquals(Duration.ofHours(1), cache("tmdb-search-people"));
        assertEquals(Duration.ofHours(1), cache("tmdb-lists"));
        assertEquals(Duration.ofHours(24), cache("tmdb-providers"));
        assertEquals(Duration.ofHours(24), cache("tmdb-provider-catalog"));
        assertEquals(Duration.ofHours(24), cache("tmdb-collections"));
    }

    private static Duration cache(String name) {
        return ConfigProvider.getConfig()
                .getValue("quarkus.cache.caffeine.\"" + name + "\".expire-after-write", Duration.class);
    }
}
