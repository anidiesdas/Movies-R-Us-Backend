package de.htw.kbe.auth.dto;

import java.time.Instant;

/**
 * Neu ausgestellte Tokens, intern zwischen {@code TokenService} und {@code AuthService}.
 *
 * @param userId                Nutzer-ID
 * @param accessToken           JWT
 * @param accessTokenExpiresAt  Ablauf des JWT
 * @param refreshToken          Refresh-Token im Klartext (nur in der Antwort, nie gespeichert)
 * @param refreshTokenExpiresAt Ablauf des Refresh-Tokens
 */
public record IssuedTokens(
        long userId,
        String accessToken,
        Instant accessTokenExpiresAt,
        String refreshToken,
        Instant refreshTokenExpiresAt) {
}
