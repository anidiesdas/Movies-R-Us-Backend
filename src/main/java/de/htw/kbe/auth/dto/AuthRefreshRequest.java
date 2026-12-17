package de.htw.kbe.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Sitzung erneuern oder abmelden.
 *
 * @param refreshToken Refresh-Token aus der letzten Anmeldung oder Erneuerung
 */
public record AuthRefreshRequest(@NotBlank @Size(max = 200) String refreshToken) {
}
