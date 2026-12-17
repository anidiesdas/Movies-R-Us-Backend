package de.htw.kbe.group.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.htw.kbe.common.config.MoviesRusConfig;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InviteCodeGeneratorTest {

    private InviteCodeGenerator generator;

    @BeforeEach
    void setUp() {
        MoviesRusConfig config = mock(MoviesRusConfig.class, RETURNS_DEEP_STUBS);
        when(config.group().inviteCodeLength()).thenReturn(8);
        generator = new InviteCodeGenerator(config);
    }

    @Test
    void generate_returnsCodeWithoutAmbiguousCharacters() {
        String code = generator.generate(candidate -> true);

        assertTrue(code.matches("[A-HJ-NP-Z2-9]{8}"), code);
    }

    @Test
    void generate_whenFirstCodesAreTaken_triesAgain() {
        AtomicInteger attempts = new AtomicInteger();

        generator.generate(candidate -> attempts.incrementAndGet() == 3);

        assertEquals(3, attempts.get());
    }

    @Test
    void generate_whenNoCodeIsFree_fails() {
        assertThrows(IllegalStateException.class, () -> generator.generate(candidate -> false));
    }
}
