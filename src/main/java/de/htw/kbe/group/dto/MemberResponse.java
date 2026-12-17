package de.htw.kbe.group.dto;

import java.time.Instant;

/**
 * Ein Mitglied einer Gruppe.
 *
 * @param userId      Nutzer-ID
 * @param displayName Anzeigename
 * @param role        Rolle in der Gruppe
 * @param joinedAt    Beitritt
 */
public record MemberResponse(long userId, String displayName, GroupRole role, Instant joinedAt) {
}
