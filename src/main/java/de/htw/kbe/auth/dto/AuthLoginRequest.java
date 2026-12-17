package de.htw.kbe.auth.dto;

import de.htw.kbe.user.dto.AccountRules;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Anmelden.
 *
 * @param email    E-Mail-Adresse
 * @param password Passwort
 */
@Schema(example = """
        {"email": "ani@example.org", "password": "popcorn-und-kino"}""")
public record AuthLoginRequest(
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Size(max = AccountRules.EMAIL_MAX)
        String email,
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Size(max = AccountRules.PASSWORD_MAX)
        String password) {
}
