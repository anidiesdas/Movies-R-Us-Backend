package de.htw.kbe.group.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Gruppe gründen.
 *
 * @param name Name, 2 bis 40 Zeichen
 */
public record GroupCreateRequest(
        @NotBlank(message = "Bitte einen Namen angeben.")
        @Size(min = 2, max = 40, message = "Der Name muss 2 bis 40 Zeichen lang sein.")
        String name) {
}
