package de.htw.kbe.social.dto;

import de.htw.kbe.gamification.dto.AvatarResponse;
import java.time.Instant;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Kommentar auf einem Profil.
 *
 * @param id             ID des Kommentars
 * @param authorId       wer ihn geschrieben hat
 * @param authorUsername Nutzername der Person, die ihn geschrieben hat
 * @param authorAvatar   ihr Avatar oder {@code null}
 * @param body           Text
 * @param createdAt      geschrieben am
 * @param deletable      ob die angemeldete Person ihn löschen darf (eigener Kommentar oder eigenes Profil)
 */
@Schema(description = "Kommentar auf einem Profil", example = """
        {"id": 3, "authorId": 7, "authorUsername": "nora.films", "authorAvatar": null,
         "body": "Wir müssen unbedingt zusammen Dune schauen!", "createdAt": "2026-12-24T20:15:00Z",
         "deletable": true}""")
public record CommentResponse(long id, long authorId, String authorUsername, AvatarResponse authorAvatar,
        String body, Instant createdAt, boolean deletable) {
}
