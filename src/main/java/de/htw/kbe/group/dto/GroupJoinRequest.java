package de.htw.kbe.group.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Einer Gruppe per Einladungscode beitreten. Groß- und Kleinschreibung sowie Leerzeichen spielen keine
 * Rolle.
 *
 * @param inviteCode Einladungscode
 */
public record GroupJoinRequest(
        @NotBlank(message = "Bitte den Einladungscode eingeben.")
        @Size(max = 20, message = "Dieser Code ist zu lang.")
        String inviteCode) {
}
