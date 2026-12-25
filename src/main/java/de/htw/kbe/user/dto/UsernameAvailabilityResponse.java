package de.htw.kbe.user.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ob ein Nutzername frei ist.
 *
 * @param username  Nutzername so, wie er gespeichert würde (klein geschrieben)
 * @param available {@code true}, wenn er erlaubt ist und noch niemand ihn hat
 */
@Schema(description = "Ob ein Nutzername frei ist", example = """
        {"username": "ani.kino", "available": true}""")
public record UsernameAvailabilityResponse(String username, boolean available) {
}
