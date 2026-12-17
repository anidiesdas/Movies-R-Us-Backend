package de.htw.kbe.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Profil ändern. Alle Felder werden vollständig ersetzt.
 *
 * @param displayName       Anzeigename, 2 bis 30 Zeichen
 * @param country           Land als ISO-3166-1-Code
 * @param streamingServices TMDB-Provider-IDs der eigenen Streamingdienste
 */
public record UserUpdateRequest(
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Size(min = AccountRules.DISPLAY_NAME_MIN, max = AccountRules.DISPLAY_NAME_MAX,
                message = AccountRules.DISPLAY_NAME_SIZE_MESSAGE)
        String displayName,
        @NotNull(message = AccountRules.REQUIRED_MESSAGE)
        @Pattern(regexp = "[A-Z]{2}", message = "Bitte ein Land als Code aus zwei Großbuchstaben angeben, z. B. DE.")
        String country,
        @NotNull(message = AccountRules.REQUIRED_MESSAGE)
        @Size(max = 50, message = "Höchstens 50 Streamingdienste.")
        List<@NotNull @Positive Integer> streamingServices) {
}
