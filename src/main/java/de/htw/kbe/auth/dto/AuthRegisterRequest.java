package de.htw.kbe.auth.dto;

import de.htw.kbe.user.dto.AccountRules;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Konto anlegen.
 *
 * @param email       E-Mail-Adresse, wird klein geschrieben gespeichert
 * @param password    Passwort, 10 bis 128 Zeichen
 * @param displayName Anzeigename, 2 bis 30 Zeichen, muss nicht eindeutig sein
 */
@Schema(example = """
        {"email": "ani@example.org", "password": "popcorn-und-kino", "displayName": "Ani"}""")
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
        @Size(min = AccountRules.DISPLAY_NAME_MIN, max = AccountRules.DISPLAY_NAME_MAX,
                message = AccountRules.DISPLAY_NAME_SIZE_MESSAGE)
        String displayName) {
}
