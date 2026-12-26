package de.htw.kbe.social.dto;

import de.htw.kbe.gamification.dto.BadgeCategory;
import java.time.Instant;

/**
 * Ein erhaltenes Abzeichen.
 *
 * @param key      Schlüssel des Meilensteins
 * @param category Gruppe in der Anzeige
 * @param nameDe   deutscher Name
 * @param nameEn   englischer Name
 * @param earnedAt erhalten am
 */
public record ProfileBadge(String key, BadgeCategory category, String nameDe, String nameEn, Instant earnedAt) {
}
