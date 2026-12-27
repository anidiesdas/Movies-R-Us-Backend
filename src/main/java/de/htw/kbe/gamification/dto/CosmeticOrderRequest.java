package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Neue Reihenfolge der Teile einer Ebene.
 *
 * @param category Ebene
 * @param keys     alle Schlüssel der Ebene in der gewünschten Reihenfolge
 */
@Schema(description = "Neue Reihenfolge der Teile einer Ebene", example = """
        {"category": "SHOES", "keys": ["shoes_loafer_black", "shoes_sneaker_black", "shoes_red_sneaker"]}""")
public record CosmeticOrderRequest(
        @NotNull(message = "Bitte eine Ebene wählen.") CosmeticCategory category,
        @NotEmpty(message = "Bitte die Reihenfolge angeben.") List<String> keys) {
}
