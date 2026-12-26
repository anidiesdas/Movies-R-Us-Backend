package de.htw.kbe.catalog.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.cache.CacheManager;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Optional;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;

@QuarkusTest
class TmdbGatewayTest {

    @Inject
    CacheManager cacheManager;

    @Test
    void caches_haveMaximumSize() {
        // Alle Caches stammen aus TmdbGateway; ohne Obergrenze füllen zufällige Suchbegriffe den Speicher
        assertFalse(cacheManager.getCacheNames().isEmpty());
        for (String name : cacheManager.getCacheNames()) {
            Optional<Long> maximumSize = ConfigProvider.getConfig()
                    .getOptionalValue("quarkus.cache.caffeine.\"" + name + "\".maximum-size", Long.class);
            assertTrue(maximumSize.filter(size -> size > 0).isPresent(), () -> "Obergrenze fehlt für " + name);
        }
    }
}
