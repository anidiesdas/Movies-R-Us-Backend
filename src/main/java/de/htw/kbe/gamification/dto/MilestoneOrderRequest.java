package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Neue Reihenfolge aller Meilensteine.
 *
 * @param keys alle Schlüssel in der gewünschten Reihenfolge
 */
@Schema(description = "Neue Reihenfolge der Meilensteine", example = """
        {"keys": ["FIRST_MOVIE", "MOVIES_10", "MARATHON"]}""")
public record MilestoneOrderRequest(@NotEmpty(message = "Bitte die Reihenfolge angeben.") List<String> keys) {
}
