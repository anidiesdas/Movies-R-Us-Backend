package de.htw.kbe.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import de.htw.kbe.common.config.MoviesRusConfig;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

@QuarkusTest
class MoviesRusConfigTest {

    @Inject
    MoviesRusConfig config;

    @Test
    void config_withoutEnvironment_usesDefaults() {
        assertEquals("http://localhost:5173", config.publicUrl());
        assertEquals(12, config.auth().bcryptCost());
        assertEquals("DE", config.tmdb().defaultRegion());
        assertFalse(config.ai().enabled());
    }
}
