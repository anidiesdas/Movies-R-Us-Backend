package de.htw.kbe.auth.dto;

import de.htw.kbe.user.dto.AccountRules;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Konto anlegen.
 *
 * @param email       E-Mail-Adresse, wird klein geschrieben gespeichert
 * @param password    Passwort, 10 bis 128 Zeichen
 * @param username    Nutzername ohne @, eindeutig; Buchstaben ohne Umlaute, Zahlen, Punkt und Unterstrich,
 *                    3 bis 30 Zeichen; wird klein geschrieben gespeichert
 */
@Schema(example = """
        {"email": "ani@example.org", "password": "popcorn-und-kino", "username": "ani.kino"}""")
public record AuthRegisterRequest(
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Email(message = "Bitte eine gültige E-Mail-Adresse angeben.")
        @Size(max = AccountRules.EMAIL_MAX, message = "Die E-Mail-Adresse ist zu lang.")
        String email,
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Size(min = AccountRules.PASSWORD_MIN, max = AccountRules.PASSWORD_MAX,
                message = AccountRules.PASSWORD_SIZE_MESSAGE)
        String password,
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Pattern(regexp = AccountRules.USERNAME_PATTERN, message = AccountRules.USERNAME_MESSAGE)
        String username) {
}
