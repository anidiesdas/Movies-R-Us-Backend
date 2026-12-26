package de.htw.kbe.social.resource;

import de.htw.kbe.common.dto.PageResponse;
import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.social.dto.CommentRequest;
import de.htw.kbe.social.dto.CommentResponse;
import de.htw.kbe.social.dto.ProfileResponse;
import de.htw.kbe.social.service.CommentService;
import de.htw.kbe.social.service.ProfileService;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Profile anderer Personen und Kommentare darauf. Nur angemeldet; unbekannte Nutzernamen antworten mit
 * {@code 404}.
 */
@Path("/api/users/{username}")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "social", description = "Profile, Freunde und Kommentare")
public class ProfileResource {

    private final ProfileService profiles;
    private final CommentService comments;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param profiles    Profile
     * @param comments    Kommentare
     * @param currentUser angemeldete Person
     */
    public ProfileResource(ProfileService profiles, CommentService comments, CurrentUser currentUser) {
        this.profiles = profiles;
        this.comments = comments;
        this.currentUser = currentUser;
    }

    /**
     * Profil einer Person.
     *
     * @param username Nutzername
     * @return Profil
     */
    @GET
    @Path("/profile")
    @Operation(summary = "Profil einer Person",
            description = "Avatar, Nutzername, Bio, Level, Zahlen, Statistiken, Geschmack, letzte Aktivität, "
                    + "Watchlist, Abzeichen und Freunde; dazu die Beziehung der angemeldeten Person. Ohne E-Mail.")
    @APIResponse(responseCode = "404", description = "Unbekannter Nutzername")
    public ProfileResponse profile(
            @Parameter(description = "Nutzername, mit oder ohne @", example = "nora.films")
            @PathParam("username") String username) {
        return profiles.profile(currentUser.id(), username);
    }

    /**
     * Kommentare auf einem Profil.
     *
     * @param username Nutzername
     * @param page     Seite, beginnt bei 0
     * @return Seite mit Kommentaren, neueste zuerst
     */
    @GET
    @Path("/comments")
    @Operation(summary = "Kommentare auf einem Profil", description = "Neueste zuerst, 20 je Seite.")
    public PageResponse<CommentResponse> comments(@PathParam("username") String username,
            @QueryParam("page") @DefaultValue("0") int page) {
        return comments.list(currentUser.id(), username, page);
    }

    /**
     * Kommentar schreiben.
     *
     * @param username Nutzername
     * @param request  Text
     * @return {@code 201} mit dem Kommentar
     */
    @POST
    @Path("/comments")
    @Operation(summary = "Kommentar schreiben", description = "Nur Freunde und die Person selbst.")
    @APIResponse(responseCode = "201", description = "Kommentar gespeichert",
            content = @Content(schema = @Schema(implementation = CommentResponse.class)))
    @APIResponse(responseCode = "403", description = "Nicht befreundet")
    public Response comment(@PathParam("username") String username, @Valid @NotNull CommentRequest request) {
        CommentResponse comment = comments.create(currentUser.id(), username, request.body());
        return Response.created(URI.create("/api/users/" + username + "/comments/" + comment.id()))
                .entity(comment).build();
    }

    /**
     * Kommentar löschen.
     *
     * @param username Nutzername
     * @param id       ID des Kommentars
     */
    @DELETE
    @Path("/comments/{id}")
    @Operation(summary = "Kommentar löschen",
            description = "Eigene Kommentare und alle Kommentare auf dem eigenen Profil.")
    @APIResponse(responseCode = "204", description = "Gelöscht")
    @APIResponse(responseCode = "403", description = "Weder eigener Kommentar noch eigenes Profil")
    @APIResponse(responseCode = "404", description = "Kein Kommentar auf diesem Profil")
    public void deleteComment(@PathParam("username") String username, @PathParam("id") long id) {
        comments.delete(currentUser.id(), username, id);
    }
}
