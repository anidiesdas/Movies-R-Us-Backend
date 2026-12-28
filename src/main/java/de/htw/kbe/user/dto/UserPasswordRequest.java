package de.htw.kbe.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Passwort ändern.
 *
 * @param currentPassword bisheriges Passwort, höchstens 128 Zeichen
 * @param newPassword     neues Passwort, 10 bis 128 Zeichen
 */
public record UserPasswordRequest(
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Size(max = AccountRules.PASSWORD_MAX, message = AccountRules.PASSWORD_TOO_LONG_MESSAGE)
        String currentPassword,
        @NotBlank(message = AccountRules.REQUIRED_MESSAGE)
        @Size(min = AccountRules.PASSWORD_MIN, max = AccountRules.PASSWORD_MAX,
                message = AccountRules.PASSWORD_SIZE_MESSAGE)
        String newPassword) {
}
