package de.htw.kbe.group.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Einstellungen einer Gruppe ändern (nur Admin).
 *
 * @param scoringMode Wertungsmodus der Gruppenstatistik
 */
public record GroupSettingsRequest(@NotNull(message = "Bitte einen Wertungsmodus wählen.") ScoringMode scoringMode) {
}
