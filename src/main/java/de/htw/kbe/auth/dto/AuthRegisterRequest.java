package de.htw.kbe.auth.dto;

import de.htw.kbe.user.dto.AccountRules;
import de.htw.kbe.user.dto.BirthDate;
import de.htw.kbe.user.dto.PersonName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Konto anlegen.
 *
 * @param email       E-Mail-Adresse, wird klein geschrieben gespeichert
 * @param password    Passwort, 10 bis 128 Zeichen
 * @param username    Nutzername ohne @, eindeutig; Buchstaben ohne Umlaute, Zahlen, Punkt und Unterstrich,
 *                    3 bis 30 Zeichen; wird klein geschrieben gespeichert
 * @param firstName   Vorname, höchstens 50 Zeichen; nur unter „Profil bearbeiten“ sichtbar
 * @param lastName    Nachname, höchstens 50 Zeichen; nur unter „Profil bearbeiten“ sichtbar
 * @param birthDate   Geburtsdatum; nicht in der Zukunft, nicht vor 1900, mindestens 16 Jahre her
 */
@Schema(example = """
        {"email": "ani@example.org", "password": "popcorn-und-kino", "username": "ani.kino",
         "firstName": "Ani", "lastName": "Kino", "birthDate": "2002-05-17"}""")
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
        String username,
        @PersonName
        String firstName,
        @PersonName
        String lastName,
        @NotNull(message = AccountRules.REQUIRED_MESSAGE)
        @BirthDate
        LocalDate birthDate) {
}
