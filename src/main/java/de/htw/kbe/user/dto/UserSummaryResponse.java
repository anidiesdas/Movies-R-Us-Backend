package de.htw.kbe.user.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Öffentliche Kurzform einer Person, z. B. in der Suche. Ohne E-Mail-Adresse und andere private Daten.
 *
 * @param id       Nutzer-ID
 * @param username Nutzername ohne @
 */
@Schema(description = "Öffentliche Kurzform einer Person", example = """
        {"id": 7, "username": "ani.kino"}""")
public record UserSummaryResponse(long id, String username) {
}
