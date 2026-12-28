package de.htw.kbe.user.dto;

import java.time.Instant;
import java.time.LocalDate;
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
 * @param createdAt         Zeitpunkt der Registrierung
 * @param firstName         Vorname; {@code null} bei Konten von vor der Pflicht
 * @param lastName          Nachname; {@code null} bei Konten von vor der Pflicht
 * @param birthDate         Geburtsdatum; {@code null} bei Konten von vor der Pflicht
 */
@Schema(description = "Das eigene Profil", example = """
        {"id": 1, "email": "ani@example.org", "username": "ani.kino", "country": "DE",
         "streamingServices": [8, 337], "createdAt": "2026-12-17T10:00:00Z",
         "firstName": "Ani", "lastName": "Kino", "birthDate": "2002-05-17"}""")
public record UserResponse(
        long id,
        String email,
        String username,
        String country,
        List<Integer> streamingServices,
        Instant createdAt,
        String firstName,
        String lastName,
        LocalDate birthDate) {
}
