package de.htw.kbe.social.dto;

import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Freundschaftsanfrage an eine Person; hat sie selbst schon angefragt, nimmt das die Anfrage an.
 *
 * @param username Nutzername, mit oder ohne @
 */
@Schema(description = "Freundschaftsanfrage", example = """
        {"username": "nora.films"}""")
public record FriendRequest(@NotBlank(message = "Bitte gib einen Nutzernamen an.") String username) {
}
