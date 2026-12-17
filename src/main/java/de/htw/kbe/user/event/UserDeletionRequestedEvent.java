package de.htw.kbe.user.event;

/**
 * Ein Konto wird gelöscht. Wird synchron in derselben Transaktion gefeuert, bevor die Zeile in
 * {@code users} verschwindet, damit andere Module aufräumen können (z. B. Admin-Rolle in Gruppen
 * weitergeben).
 *
 * @param userId ID des Kontos
 */
public record UserDeletionRequestedEvent(long userId) {
}
