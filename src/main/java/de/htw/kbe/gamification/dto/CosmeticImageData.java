package de.htw.kbe.gamification.dto;

import java.time.Instant;

/**
 * Hochgeladenes Bild eines Cosmetics zum Ausliefern.
 *
 * @param contentType {@code image/webp} oder {@code image/png}
 * @param data        Bilddaten
 * @param updatedAt   letzte Änderung, dient als Version
 */
public record CosmeticImageData(String contentType, byte[] data, Instant updatedAt) {
}
