package de.htw.kbe.social.dto;

import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Eigene Freunde und offene Anfragen.
 *
 * @param friends  Freunde, zuletzt angenommene zuerst
 * @param incoming Anfragen an die angemeldete Person
 * @param outgoing eigene Anfragen, die noch offen sind
 */
@Schema(description = "Freunde und offene Anfragen", example = """
        {"friends": [{"id": 7, "username": "nora.films", "avatar": null, "since": "2026-12-20T18:00:00Z"}],
         "incoming": [], "outgoing": []}""")
public record FriendsResponse(List<FriendResponse> friends, List<FriendResponse> incoming,
        List<FriendResponse> outgoing) {
}
