package de.htw.kbe.user.event;

/**
 * Das Passwort eines Kontos wurde geändert; {@code auth} beendet daraufhin alle Sitzungen.
 *
 * @param userId ID des Kontos
 */
public record UserPasswordChangedEvent(long userId) {
}
