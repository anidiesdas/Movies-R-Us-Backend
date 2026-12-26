package de.htw.kbe.social.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.social.dto.FriendRequest;
import de.htw.kbe.social.dto.FriendsResponse;
import de.htw.kbe.social.dto.FriendshipResponse;
import de.htw.kbe.social.service.FriendService;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Eigene Freunde und Freundschaftsanfragen.
 */
@Path("/api/me/friends")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "social", description = "Profile, Freunde und Kommentare")
public class FriendResource {

    private final FriendService friends;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param friends     Freundschaften
     * @param currentUser angemeldete Person
     */
    public FriendResource(FriendService friends, CurrentUser currentUser) {
        this.friends = friends;
        this.currentUser = currentUser;
    }

    /**
     * Eigene Freunde und offene Anfragen.
     *
     * @return Freunde, Anfragen an mich und eigene Anfragen
     */
    @GET
    @Operation(summary = "Eigene Freunde und offene Anfragen")
    public FriendsResponse list() {
        return friends.list(currentUser.id());
    }

    /**
     * Person anfragen oder ihre Anfrage annehmen.
     *
     * @param request Nutzername
     * @return neue Beziehung
     */
    @POST
    @Operation(summary = "Freundschaftsanfrage senden oder annehmen",
            description = "Hat die Person schon angefragt, nimmt das ihre Anfrage an.")
    @APIResponse(responseCode = "400", description = "Eigene Person")
    @APIResponse(responseCode = "404", description = "Unbekannter Nutzername")
    @APIResponse(responseCode = "409", description = "Schon befreundet oder Anfrage schon offen")
    public FriendshipResponse request(@Valid @NotNull FriendRequest request) {
        return friends.request(currentUser.id(), request.username());
    }

    /**
     * Freundschaft beenden, Anfrage ablehnen oder eigene Anfrage zurückziehen.
     *
     * @param userId andere Person
     */
    @DELETE
    @Path("/{userId}")
    @Operation(summary = "Freundschaft beenden, Anfrage ablehnen oder zurückziehen")
    @APIResponse(responseCode = "204", description = "Entfernt")
    @APIResponse(responseCode = "404", description = "Weder Freundschaft noch Anfrage")
    public void remove(@PathParam("userId") long userId) {
        friends.remove(currentUser.id(), userId);
    }
}
