package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Avatar zusammenstellen: ein Teil je Kategorie.
 *
 * @param parts Schlüssel des Cosmetics je Kategorie; Pflicht sind nur die Kategorien mit
 *              {@link CosmeticCategory#required()}
 */
@Schema(description = "Avatar zusammenstellen", example = """
        {"parts": {"BACKGROUND": "background_cinema", "BODY": "body_female_3", "FACE": "face_friendly",
         "OUTFIT": "outfit_sweater_blue_jeans", "HAIR_FRONT": "hair_curly", "FRAME": "frame_simple"}}""")
public record AvatarRequest(
        @NotNull(message = "Bitte wähle die Teile deines Avatars.")
        Map<@NotNull CosmeticCategory, @NotBlank(message = "Bitte wähle ein Teil.") String> parts) {
}
