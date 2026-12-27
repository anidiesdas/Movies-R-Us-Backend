package de.htw.kbe.auth.dto;

import java.time.Instant;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Antwort auf die Anmeldung zur Verwaltung. Es gibt kein Refresh-Token: Nach Ablauf meldet man sich neu an.
 *
 * @param accessToken          JWT mit der Rolle {@code admin} für den Header {@code Authorization: Bearer …}
 * @param accessTokenExpiresAt Ablauf des JWT
 */
@Schema(description = "Zugang zur Verwaltung", example = """
        {"accessToken": "eyJ…", "accessTokenExpiresAt": "2026-12-25T12:00:00Z"}""")
public record AdminTokenResponse(String accessToken, Instant accessTokenExpiresAt) {
}
