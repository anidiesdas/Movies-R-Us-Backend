package de.htw.kbe.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.common.config.MoviesRusConfig;
import io.quarkus.cache.CacheManager;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Optional;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;

@QuarkusTest
class MoviesRusConfigTest {

    @Inject
    MoviesRusConfig config;

    @Inject
    CacheManager cacheManager;

    @Test
    void config_withoutEnvironment_usesDefaults() {
        assertEquals("http://localhost:5173", config.publicUrl());
        assertEquals(12, config.auth().bcryptCost());
        assertEquals("DE", config.tmdb().defaultRegion());
        assertFalse(config.ai().enabled());
    }

    @Test
    void caches_haveMaximumSize() {
        assertFalse(cacheManager.getCacheNames().isEmpty());
        for (String name : cacheManager.getCacheNames()) {
            Optional<Long> maximumSize = ConfigProvider.getConfig()
                    .getOptionalValue("quarkus.cache.caffeine.\"" + name + "\".maximum-size", Long.class);
            assertTrue(maximumSize.filter(size -> size > 0).isPresent(), () -> "Obergrenze fehlt für " + name);
        }
    }
}
