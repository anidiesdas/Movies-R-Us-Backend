package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Neue Reihenfolge aller Kategorien.
 *
 * @param keys alle Schlüssel in der gewünschten Reihenfolge
 */
@Schema(description = "Neue Reihenfolge der Kategorien", example = """
        {"keys": ["MOVIES", "GENRES", "SERIES"]}""")
public record BadgeCategoryOrderRequest(@NotEmpty(message = "Bitte die Reihenfolge angeben.") List<String> keys) {
}
