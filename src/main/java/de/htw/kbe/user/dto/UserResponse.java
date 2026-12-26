package de.htw.kbe.user.dto;

import java.time.Instant;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Das eigene Profil.
 *
 * @param id                Nutzer-ID
 * @param email             E-Mail-Adresse
 * @param username          Nutzername ohne @, klein geschrieben
 * @param country           Land als ISO-3166-1-Code, z. B. für Streaming-Anbieter
 * @param streamingServices TMDB-Provider-IDs der eigenen Streamingdienste
 * @param bio               kurzer Text über sich fürs Profil, höchstens 300 Zeichen, leer ohne Angabe
 * @param createdAt         Zeitpunkt der Registrierung
 */
@Schema(description = "Das eigene Profil", example = """
        {"id": 1, "email": "ani@example.org", "username": "ani.kino", "country": "DE",
         "streamingServices": [8, 337], "bio": "Ghibli, Nolan und zu viel Popcorn.",
         "createdAt": "2026-12-17T10:00:00Z"}""")
public record UserResponse(
        long id,
        String email,
        String username,
        String country,
        List<Integer> streamingServices,
        String bio,
        Instant createdAt) {
}
