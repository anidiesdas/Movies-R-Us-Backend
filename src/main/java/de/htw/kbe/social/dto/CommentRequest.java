package de.htw.kbe.social.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Kommentar auf einem Profil schreiben.
 *
 * @param body Text, 1 bis 500 Zeichen
 */
@Schema(description = "Kommentar schreiben", example = """
        {"body": "Wir müssen unbedingt zusammen Dune schauen!"}""")
public record CommentRequest(
        @NotBlank(message = "Bitte schreib einen Kommentar.")
        @Size(max = 500, message = "Ein Kommentar darf höchstens 500 Zeichen lang sein.") String body) {
}
