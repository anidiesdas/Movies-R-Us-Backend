package de.htw.kbe.group.resource;

import de.htw.kbe.common.NotImplementedYetException;
import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.group.dto.GroupCreateRequest;
import de.htw.kbe.group.dto.GroupJoinRequest;
import de.htw.kbe.group.dto.GroupMovieRequest;
import de.htw.kbe.group.dto.GroupMovieResponse;
import de.htw.kbe.group.dto.GroupResponse;
import de.htw.kbe.group.dto.GroupSettingsRequest;
import de.htw.kbe.group.service.GroupService;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Gruppen, Mitglieder, Einstellungen und Gruppenfilme. Fremde Gruppen antworten mit {@code 404}.
 */
@Path("/api/groups")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "group", description = "Gruppen, Mitglieder und Gruppenfilme")
public class GroupResource {

    private static final String GROUPS_PATH = "/api/groups/";

    private final GroupService groups;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param groups      Gruppen
     * @param currentUser angemeldete Person
     */
    public GroupResource(GroupService groups, CurrentUser currentUser) {
        this.groups = groups;
        this.currentUser = currentUser;
    }

    /**
     * Eigene Gruppen.
     *
     * @return Gruppen mit Mitgliedern
     */
    @GET
    @Operation(summary = "Eigene Gruppen")
    public List<GroupResponse> list() {
        return groups.listMine(currentUser.id());
    }

    /**
     * Gruppe gründen.
     *
     * @param request Name
     * @return {@code 201} mit der Gruppe
     */
    @POST
    @Operation(summary = "Gruppe gründen", description = "Die gründende Person wird Admin.")
    @APIResponse(responseCode = "201", description = "Gruppe gegründet",
            content = @Content(schema = @Schema(implementation = GroupResponse.class)))
    public Response create(@Valid @NotNull GroupCreateRequest request) {
        GroupResponse group = groups.create(currentUser.id(), request.name());
        return Response.created(URI.create(GROUPS_PATH + group.id())).entity(group).build();
    }

    /**
     * Per Einladungscode beitreten.
     *
     * @param request Einladungscode
     * @return die Gruppe
     */
    @POST
    @Path("/join")
    @Operation(summary = "Per Einladungscode beitreten")
    @APIResponse(responseCode = "404", description = "Kein Gruppe mit diesem Code")
    @APIResponse(responseCode = "409", description = "Schon Mitglied")
    public GroupResponse join(@Valid @NotNull GroupJoinRequest request) {
        return groups.join(currentUser.id(), request.inviteCode());
    }

    /**
     * Eine Gruppe.
     *
     * @param id Gruppen-ID
     * @return die Gruppe
     */
    @GET
    @Path("/{id: \\d+}")
    @Operation(summary = "Gruppe mit Mitgliedern", description = "Nur für Mitglieder, sonst 404.")
    public GroupResponse get(@PathParam("id") long id) {
        return groups.get(currentUser.id(), id);
    }

    /**
     * Mitglied entfernen oder selbst austreten.
     *
     * @param id     Gruppen-ID
     * @param userId Mitglied
     */
    @DELETE
    @Path("/{id: \\d+}/members/{userId: \\d+}")
    @Operation(summary = "Mitglied entfernen oder austreten",
            description = "Admins dürfen andere entfernen, alle dürfen selbst austreten. Geht die letzte Admin, "
                    + "wird das älteste Mitglied Admin; eine leere Gruppe wird gelöscht.")
    @APIResponse(responseCode = "204", description = "Entfernt")
    public void removeMember(@PathParam("id") long id, @PathParam("userId") long userId) {
        groups.removeMember(currentUser.id(), id, userId);
    }

    /**
     * Einstellungen ändern (nur Admin).
     *
     * @param id      Gruppen-ID
     * @param request Wertungsmodus
     * @return die geänderte Gruppe
     */
    @PUT
    @Path("/{id: \\d+}/settings")
    @Operation(summary = "Wertungsmodus setzen", description = "Nur für Admins.")
    public GroupResponse updateSettings(@PathParam("id") long id, @Valid @NotNull GroupSettingsRequest request) {
        return groups.updateSettings(currentUser.id(), id, request.scoringMode());
    }

    /**
     * Gruppenfilme.
     *
     * @param id Gruppen-ID
     * @return Gruppenfilme, neueste zuerst
     */
    @GET
    @Path("/{id: \\d+}/movies")
    @Operation(summary = "Gruppenfilme lesen")
    public List<GroupMovieResponse> listMovies(@PathParam("id") long id) {
        return groups.listMovies(currentUser.id(), id);
    }

    /**
     * Film zur Gruppe hinzufügen (nur Admin).
     *
     * @param id      Gruppen-ID
     * @param request TMDB-ID
     * @return {@code 201} mit dem Gruppenfilm
     */
    @POST
    @Path("/{id: \\d+}/movies")
    @Operation(summary = "Film zur Gruppe hinzufügen", description = "Nur für Admins; Mitglieder schlagen vor.")
    @APIResponse(responseCode = "201", description = "Hinzugefügt",
            content = @Content(schema = @Schema(implementation = GroupMovieResponse.class)))
    @APIResponse(responseCode = "409", description = "Film schon in der Gruppe")
    public Response addMovie(@PathParam("id") long id, @Valid @NotNull GroupMovieRequest request) {
        GroupMovieResponse movie = groups.addMovie(currentUser.id(), id, request.tmdbId());
        return Response.created(URI.create(GROUPS_PATH + id + "/movies/" + movie.tmdbId())).entity(movie).build();
    }

    /**
     * Film aus der Gruppe entfernen (nur Admin).
     *
     * @param id     Gruppen-ID
     * @param tmdbId TMDB-ID
     */
    @DELETE
    @Path("/{id: \\d+}/movies/{tmdbId: \\d+}")
    @Operation(summary = "Film aus der Gruppe entfernen", description = "Nur für Admins.")
    @APIResponse(responseCode = "204", description = "Entfernt")
    public void removeMovie(@PathParam("id") long id, @PathParam("tmdbId") long tmdbId) {
        groups.removeMovie(currentUser.id(), id, tmdbId);
    }

    /**
     * Film vorschlagen; folgt in Meilenstein 5.
     *
     * @param id Gruppen-ID
     * @return nie, immer {@code 501}
     */
    @POST
    @Path("/{id: \\d+}/proposals")
    @Operation(summary = "Film vorschlagen (Mitglied)", description = "Noch nicht umgesetzt, antwortet mit 501.")
    @APIResponse(responseCode = "501", description = "Noch nicht umgesetzt")
    public Response propose(@PathParam("id") long id) {
        throw new NotImplementedYetException();
    }

    /**
     * Vorschlag annehmen oder ablehnen; folgt in Meilenstein 5.
     *
     * @param id         Gruppen-ID
     * @param proposalId Vorschlag
     * @return nie, immer {@code 501}
     */
    @PUT
    @Path("/{id: \\d+}/proposals/{proposalId: \\d+}")
    @Operation(summary = "Vorschlag annehmen oder ablehnen (Admin)",
            description = "Noch nicht umgesetzt, antwortet mit 501.")
    @APIResponse(responseCode = "501", description = "Noch nicht umgesetzt")
    public Response decideProposal(@PathParam("id") long id, @PathParam("proposalId") long proposalId) {
        throw new NotImplementedYetException();
    }
}
