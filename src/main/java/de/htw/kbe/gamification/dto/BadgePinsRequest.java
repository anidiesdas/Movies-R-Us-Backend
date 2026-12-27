package de.htw.kbe.gamification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Abzeichen, die im Profil angepinnt sind. Ersetzt die bisherige Auswahl ganz.
 *
 * @param keys Schlüssel erreichter Abzeichen in der gewünschten Reihenfolge, höchstens {@link #MAX_PINS};
 *             eine leere Liste löst alle
 */
@Schema(description = "Angepinnte Abzeichen im Profil", example = """
        {"keys": ["MARATHON", "FIRST_MOVIE"]}""")
public record BadgePinsRequest(
        @NotNull(message = "Bitte die angepinnten Abzeichen angeben.")
        @Size(max = MAX_PINS, message = "Du kannst höchstens drei Abzeichen anpinnen.")
        List<@NotBlank(message = "Bitte wähle ein Abzeichen.") String> keys) {

    /** So viele Abzeichen lassen sich anpinnen; die Datenbank prüft dieselbe Grenze. */
    public static final int MAX_PINS = 3;
}
