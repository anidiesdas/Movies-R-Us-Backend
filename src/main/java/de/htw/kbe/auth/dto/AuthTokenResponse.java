package de.htw.kbe.auth.dto;

import de.htw.kbe.user.dto.UserResponse;
import java.time.Instant;

/**
 * Antwort auf Registrierung, Anmeldung und Erneuerung: neue Tokens und das eigene Profil.
 *
 * @param accessToken           JWT für den Header {@code Authorization: Bearer …}
 * @param accessTokenExpiresAt  Ablauf des JWT
 * @param refreshToken          Refresh-Token; nach jeder Erneuerung ein neues
 * @param refreshTokenExpiresAt Ablauf des Refresh-Tokens
 * @param user                  das eigene Profil
 */
public record AuthTokenResponse(
        String accessToken,
        Instant accessTokenExpiresAt,
        String refreshToken,
        Instant refreshTokenExpiresAt,
        UserResponse user) {
}
