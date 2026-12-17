package de.htw.kbe.user.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Konto löschen; zur Sicherheit wird das Passwort noch einmal abgefragt.
 *
 * @param password aktuelles Passwort
 */
public record UserDeleteRequest(@NotBlank(message = AccountRules.REQUIRED_MESSAGE) String password) {
}
