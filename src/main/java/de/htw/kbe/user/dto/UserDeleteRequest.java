package de.htw.kbe.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Konto löschen; zur Sicherheit wird das Passwort noch einmal abgefragt.
 *
 * @param password aktuelles Passwort, höchstens 128 Zeichen
 */
public record UserDeleteRequest(
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Size(max = AccountRules.PASSWORD_MAX, message = AccountRules.PASSWORD_TOO_LONG_MESSAGE)
        String password) {
}
