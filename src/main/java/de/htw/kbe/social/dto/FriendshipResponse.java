package de.htw.kbe.social.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Beziehung zu einer Person nach einer Anfrage.
 *
 * @param userId Person
 * @param state  Beziehung aus Sicht der angemeldeten Person
 */
@Schema(description = "Beziehung zu einer Person", example = """
        {"userId": 7, "state": "REQUEST_SENT"}""")
public record FriendshipResponse(long userId, FriendshipState state) {
}
