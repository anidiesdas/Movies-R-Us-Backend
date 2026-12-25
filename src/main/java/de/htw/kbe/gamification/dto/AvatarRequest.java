package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Avatar zusammenstellen: ein Teil je Kategorie.
 *
 * @param parts Schlüssel des Cosmetics je Kategorie; Zubehör ist freiwillig, alle anderen Kategorien sind Pflicht
 */
@Schema(description = "Avatar zusammenstellen", example = """
        {"parts": {"BASE": "base_round", "SKIN_TONE": "skin_3", "HAIR": "hair_curly",
         "OUTFIT": "outfit_hoodie", "BACKGROUND": "background_cinema", "FRAME": "frame_simple"}}""")
public record AvatarRequest(
        @NotNull(message = "Bitte wähle die Teile deines Avatars.")
        Map<@NotNull CosmeticCategory, @NotBlank(message = "Bitte wähle ein Teil.") String> parts) {
}
