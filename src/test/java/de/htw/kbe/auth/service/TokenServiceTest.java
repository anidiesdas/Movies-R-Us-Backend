package de.htw.kbe.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.htw.kbe.auth.entity.RefreshToken;
import de.htw.kbe.auth.repository.RefreshTokenRepository;
import de.htw.kbe.common.UnauthenticatedException;
import de.htw.kbe.common.config.MoviesRusConfig;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TokenServiceTest {

    private static final String HASH = "hash";
    private static final Instant NOW = Instant.parse("2026-12-17T12:00:00Z");
    private static final long USER_ID = 7L;
    private static final String TOKEN = "altes-token";

    private RefreshTokenRepository repository;
    private TokenService service;

    @BeforeEach
    void setUp() {
        repository = mock(RefreshTokenRepository.class);
        MoviesRusConfig config = mock(MoviesRusConfig.class, RETURNS_DEEP_STUBS);
        when(config.auth().refreshReuseGraceSeconds()).thenReturn(30);
        when(config.auth().refreshTokenDays()).thenReturn(14);
        when(config.auth().accessTokenMinutes()).thenReturn(60);
        service = new TokenService(repository, Clock.fixed(NOW, ZoneOffset.UTC), config);
    }

    @Test
    void rotate_withRotatedTokenAfterGrace_revokesAllSessions() {
        RefreshToken stolen = rotatedToken(NOW.minusSeconds(120));
        when(repository.findByHash(anyString())).thenReturn(Optional.of(stolen));

        assertThrows(UnauthenticatedException.class, () -> service.rotate(TOKEN));

        verify(repository).revokeAllForUser(USER_ID, NOW);
    }

    @Test
    void rotate_withRotatedTokenWithinGrace_keepsOtherSessions() {
        RefreshToken parallel = rotatedToken(NOW.minusSeconds(5));
        when(repository.findByHash(anyString())).thenReturn(Optional.of(parallel));

        assertThrows(UnauthenticatedException.class, () -> service.rotate(TOKEN));

        verify(repository, never()).revokeAllForUser(anyLong(), any());
    }

    @Test
    void rotate_withLoggedOutToken_keepsOtherSessions() {
        RefreshToken loggedOut = new RefreshToken(USER_ID, HASH, NOW.plusSeconds(3600));
        loggedOut.setRevokedAt(NOW.minusSeconds(600));
        when(repository.findByHash(anyString())).thenReturn(Optional.of(loggedOut));

        assertThrows(UnauthenticatedException.class, () -> service.rotate(TOKEN));

        verify(repository, never()).revokeAllForUser(anyLong(), any());
    }

    @Test
    void rotate_withExpiredToken_isRejected() {
        RefreshToken expired = new RefreshToken(USER_ID, HASH, NOW.minusSeconds(1));
        when(repository.findByHash(anyString())).thenReturn(Optional.of(expired));

        assertThrows(UnauthenticatedException.class, () -> service.rotate(TOKEN));
    }

    @Test
    void rotate_whenParallelRequestRotatedFirst_isRejectedWithoutRevokingAll() {
        RefreshToken active = new RefreshToken(USER_ID, HASH, NOW.plusSeconds(3600));
        when(repository.findByHash(anyString())).thenReturn(Optional.of(active));
        when(repository.revokeIfActive(any(), any())).thenReturn(0);

        assertThrows(UnauthenticatedException.class, () -> service.rotate(TOKEN));

        verify(repository, never()).persist(any(RefreshToken.class));
        verify(repository, never()).revokeAllForUser(anyLong(), any());
    }

    @Test
    void revoke_withActiveToken_returnsUserId() {
        RefreshToken active = new RefreshToken(USER_ID, HASH, NOW.plusSeconds(3600));
        when(repository.findByHash(anyString())).thenReturn(Optional.of(active));
        when(repository.revokeIfActive(any(), any())).thenReturn(1);

        assertEquals(USER_ID, service.revoke(TOKEN));
    }

    @Test
    void revoke_withRotatedToken_returnsNoSession() {
        when(repository.findByHash(anyString())).thenReturn(Optional.of(rotatedToken(NOW.minusSeconds(120))));
        when(repository.revokeIfActive(any(), any())).thenReturn(0);

        assertEquals(TokenService.NO_SESSION, service.revoke(TOKEN));
    }

    @Test
    void revoke_withExpiredToken_returnsNoSession() {
        RefreshToken expired = new RefreshToken(USER_ID, HASH, NOW.minusSeconds(1));
        when(repository.findByHash(anyString())).thenReturn(Optional.of(expired));
        when(repository.revokeIfActive(any(), any())).thenReturn(1);

        assertEquals(TokenService.NO_SESSION, service.revoke(TOKEN));
    }

    private static RefreshToken rotatedToken(Instant revokedAt) {
        RefreshToken token = new RefreshToken(USER_ID, HASH, NOW.plusSeconds(3600));
        token.setRevokedAt(revokedAt);
        token.setReplacedById(99L);
        return token;
    }
}
