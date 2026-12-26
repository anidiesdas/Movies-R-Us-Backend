package de.htw.kbe.social.dto;

import de.htw.kbe.gamification.dto.AvatarResponse;
import java.time.Instant;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eine Person in der Freundesliste oder in einer Anfrage.
 *
 * @param id       Nutzer-ID
 * @param username Nutzername ohne @
 * @param avatar   Avatar oder {@code null}, solange die Person keinen hat
 * @param since    befreundet seit bzw. angefragt am
 */
@Schema(description = "Person in der Freundesliste", example = """
        {"id": 7, "username": "nora.films", "avatar": null, "since": "2026-12-20T18:00:00Z"}""")
public record FriendResponse(long id, String username, AvatarResponse avatar, Instant since) {
}
