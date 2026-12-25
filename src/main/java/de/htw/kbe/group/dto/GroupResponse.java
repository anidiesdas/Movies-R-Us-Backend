package de.htw.kbe.group.dto;

import java.time.Instant;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eine Gruppe mit allen Mitgliedern, aus Sicht der angemeldeten Person.
 *
 * @param id          Gruppen-ID
 * @param name        Name
 * @param inviteCode  Einladungscode zum Teilen
 * @param scoringMode Wertungsmodus der Gruppenstatistik
 * @param myRole      eigene Rolle
 * @param members     Mitglieder, älteste Mitgliedschaft zuerst
 * @param createdAt   Gründung
 */
@Schema(description = "Eine Gruppe", example = """
        {"id": 3, "name": "Filmclub Lichtenberg", "inviteCode": "K7MX2PQA", "scoringMode": "ALL_MOVIES",
         "myRole": "ADMIN", "members": [{"userId": 1, "username": "ani.kino", "role": "ADMIN",
         "joinedAt": "2026-12-17T10:00:00Z"}], "createdAt": "2026-12-17T10:00:00Z"}""")
public record GroupResponse(
        long id,
        String name,
        String inviteCode,
        ScoringMode scoringMode,
        GroupRole myRole,
        List<MemberResponse> members,
        Instant createdAt) {
}
