package de.htw.kbe.gamification.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Avatar zusammenstellen: ein Teil je Kategorie, dazu Augen und Mund einstellen.
 *
 * @param parts Schlüssel des Cosmetics je Kategorie; Pflicht sind nur die Kategorien mit
 *              {@link CosmeticCategory#required()}
 * @param face  Höhe, Abstand und Größe von Augen und Mund; ohne Angabe alles auf Stufe 2
 */
@Schema(description = "Avatar zusammenstellen", example = """
        {"parts": {"BACKGROUND": "background_studio_cream", "BODY": "body_3", "FACE": "eyes_dot",
         "MOUTH": "mouth_smile", "OUTFIT": "outfit_sweater_blue_jeans", "HAIR_FRONT": "hair_wavy_brown",
         "FRAME": "frame_simple"},
         "face": {"eyeHeight": 2, "eyeSpacing": 3, "eyeSize": 2, "mouthHeight": 1, "mouthSize": 2}}""")
public record AvatarRequest(
        @NotNull(message = "Bitte wähle die Teile deines Avatars.")
        Map<@NotNull CosmeticCategory, @NotBlank(message = "Bitte wähle ein Teil.") String> parts,
        @Valid AvatarFace face) {
}
