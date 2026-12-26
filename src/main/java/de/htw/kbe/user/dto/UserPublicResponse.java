package de.htw.kbe.user.dto;

import java.time.Instant;

/**
 * Öffentliche Angaben einer Person fürs Profil. Ohne E-Mail-Adresse und andere private Daten.
 *
 * @param id        Nutzer-ID
 * @param username  Nutzername ohne @
 * @param bio       kurzer Text über sich, leer ohne Angabe
 * @param createdAt Zeitpunkt der Registrierung
 */
public record UserPublicResponse(long id, String username, String bio, Instant createdAt) {
}
