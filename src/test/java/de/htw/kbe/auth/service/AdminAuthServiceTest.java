package de.htw.kbe.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.htw.kbe.auth.dto.AuthLoginRequest;
import de.htw.kbe.common.UnauthenticatedException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.user.service.PasswordHasher;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdminAuthServiceTest {

    private static final String EMAIL = "admin@example.org";
    private static final String PASSWORD = "richtig-richtig";
    private static final String HASH = "$2a$04$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ01234";
    private static final String TWO_A = "$2a$12$xyz";
    private static final Instant NOW = Instant.parse("2026-12-25T12:00:00Z");

    private PasswordHasher hasher;
    private MoviesRusConfig config;

    @BeforeEach
    void setUp() {
        hasher = mock(PasswordHasher.class);
        config = mock(MoviesRusConfig.class, RETURNS_DEEP_STUBS);
        when(config.auth().accessTokenMinutes()).thenReturn(60);
        when(config.auth().maxFailedLogins()).thenReturn(5);
        when(config.auth().lockMinutes()).thenReturn(15);
        when(config.admin().email()).thenReturn(Optional.of(EMAIL));
        when(config.admin().passwordHash()).thenReturn(Optional.of(HASH));
        when(hasher.matches(anyString(), anyString())).thenReturn(false);
        when(hasher.matches(PASSWORD, HASH)).thenReturn(true);
    }

    @Test
    void login_notConfigured_isRejectedWithTheSameMessage() {
        when(config.admin().passwordHash()).thenReturn(Optional.of(" "));
        AdminAuthService service = service();

        UnauthenticatedException error = assertThrows(UnauthenticatedException.class,
                () -> service.login(new AuthLoginRequest(EMAIL, PASSWORD)));

        assertEquals("E-Mail oder Passwort falsch.", error.getMessage());
        verify(hasher).simulateCheck(PASSWORD);
    }

    @Test
    void login_afterFiveFailures_rejectsEvenTheRightPassword() {
        AdminAuthService service = service();
        for (int i = 0; i < 5; i++) {
            assertThrows(UnauthenticatedException.class,
                    () -> service.login(new AuthLoginRequest(EMAIL, "falsch-falsch")));
        }

        assertThrows(UnauthenticatedException.class, () -> service.login(new AuthLoginRequest(EMAIL, PASSWORD)));
    }

    @Test
    void login_wrongEmail_isRejected() {
        AdminAuthService service = service();

        assertThrows(UnauthenticatedException.class,
                () -> service.login(new AuthLoginRequest("jemand@example.org", PASSWORD)));
    }

    @Test
    void login_invalidHash_isRejectedInsteadOfFailing() {
        when(hasher.matches(PASSWORD, HASH)).thenThrow(new IllegalArgumentException("kaputt"));
        AdminAuthService service = service();

        assertThrows(UnauthenticatedException.class, () -> service.login(new AuthLoginRequest(EMAIL, PASSWORD)));
    }

    @Test
    void normalizeHash_otherBcryptVariants_becomeTwoA() {
        assertEquals(TWO_A, AdminAuthService.normalizeHash("$2y$12$xyz"));
        assertEquals(TWO_A, AdminAuthService.normalizeHash("$2b$12$xyz"));
        assertEquals(TWO_A, AdminAuthService.normalizeHash(TWO_A));
        assertEquals("kein-hash", AdminAuthService.normalizeHash("kein-hash"));
    }

    private AdminAuthService service() {
        return new AdminAuthService(hasher, Clock.fixed(NOW, ZoneOffset.UTC), config);
    }
}
