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
 * @param username          Nutzername ohne @, eindeutig (Regeln wie bei der Registrierung)
 * @param country           Land als ISO-3166-1-Code
 * @param streamingServices TMDB-Provider-IDs der eigenen Streamingdienste
 * @param bio               kurzer Text über sich fürs Profil, höchstens 300 Zeichen; ohne Angabe bleibt er, wie
 *                          er ist
 */
public record UserUpdateRequest(
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Pattern(regexp = AccountRules.USERNAME_PATTERN, message = AccountRules.USERNAME_MESSAGE)
        String username,
        @NotNull(message = AccountRules.REQUIRED_MESSAGE)
        @Pattern(regexp = "[A-Z]{2}", message = "Bitte ein Land als Code aus zwei Großbuchstaben angeben, z. B. DE.")
        String country,
        @NotNull(message = AccountRules.REQUIRED_MESSAGE)
        @Size(max = 50, message = "Höchstens 50 Streamingdienste.")
        List<@NotNull @Positive Integer> streamingServices,
        @Size(max = 300, message = "Die Bio darf höchstens 300 Zeichen lang sein.")
        String bio) {
}
