package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.gamification.dto.AvatarRequest;
import de.htw.kbe.gamification.dto.AvatarResponse;
import de.htw.kbe.gamification.service.AvatarService;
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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Eigene Avatare: mehrere speichern, einen als Profilbild wählen, löschen.
 */
@Path(AvatarsResource.PATH)
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "gamification", description = "Erfahrungspunkte, Level, Spielfeld und Abzeichen")
public class AvatarsResource {

    /** Pfad der Resource. */
    static final String PATH = "/api/me/avatars";
    private static final String ID = "/{id: \\d+}";
    private static final String NOT_OWN = "Kein eigener Avatar mit dieser ID";

    private final AvatarService avatars;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param avatars     Avatare
     * @param currentUser angemeldete Person
     */
    public AvatarsResource(AvatarService avatars, CurrentUser currentUser) {
        this.avatars = avatars;
        this.currentUser = currentUser;
    }

    /**
     * Alle eigenen Avatare.
     *
     * @return Avatare, ältester zuerst
     */
    @GET
    @Operation(summary = "Eigene Avatare lesen",
            description = "In der Reihenfolge, in der sie entstanden sind; genau einer ist aktiv (active) und das "
                    + "Profilbild. Leer, solange es keinen gibt.")
    public List<AvatarResponse> list() {
        return avatars.list(currentUser.id());
    }

    /**
     * Weiteren Avatar speichern.
     *
     * @param request Teile je Kategorie, Haut-, Haar- und Augenfarbe, Gesicht
     * @return {@code 201} mit dem Avatar, der jetzt das Profilbild ist
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Weiteren Avatar speichern",
            description = "Wie PUT /api/me/avatar, nur als neuer Avatar; er wird das Profilbild. Höchstens 20.")
    @APIResponse(responseCode = "201", description = "Gespeichert und aktiv",
            content = @Content(schema = @Schema(implementation = AvatarResponse.class)))
    @APIResponse(responseCode = "400", description = "Teil fehlt, ist unbekannt oder gesperrt")
    @APIResponse(responseCode = "409", description = "Höchstzahl gespeicherter Avatare erreicht")
    public Response create(@Valid @NotNull AvatarRequest request) {
        AvatarResponse avatar = avatars.create(currentUser.id(), request);
        return Response.created(URI.create(PATH + "/" + avatar.id())).entity(avatar).build();
    }

    /**
     * Eigenen Avatar ändern.
     *
     * @param id      ID des Avatars
     * @param request Teile je Kategorie, Haut-, Haar- und Augenfarbe, Gesicht
     * @return gespeicherter Avatar, jetzt das Profilbild
     */
    @PUT
    @Path(ID)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Eigenen Avatar ändern", description = "Wer speichert, macht den Avatar zum Profilbild.")
    @APIResponse(responseCode = "400", description = "Teil fehlt, ist unbekannt oder gesperrt")
    @APIResponse(responseCode = "404", description = NOT_OWN)
    public AvatarResponse update(@PathParam("id") long id, @Valid @NotNull AvatarRequest request) {
        return avatars.update(currentUser.id(), id, request);
    }

    /**
     * Avatar zum Profilbild machen.
     *
     * @param id ID des Avatars
     * @return jetzt aktiver Avatar
     */
    @POST
    @Path(ID + "/activate")
    @Operation(summary = "Avatar als Profilbild wählen", description = "Der bisher aktive Avatar bleibt gespeichert.")
    @APIResponse(responseCode = "404", description = NOT_OWN)
    public AvatarResponse activate(@PathParam("id") long id) {
        return avatars.activate(currentUser.id(), id);
    }

    /**
     * Einen eigenen Avatar löschen.
     *
     * @param id ID des Avatars
     */
    @DELETE
    @Path(ID)
    @Operation(summary = "Avatar löschen")
    @APIResponse(responseCode = "204", description = "Gelöscht")
    @APIResponse(responseCode = "404", description = NOT_OWN)
    @APIResponse(responseCode = "409", description = "Der aktive Avatar lässt sich nicht löschen")
    public void delete(@PathParam("id") long id) {
        avatars.delete(currentUser.id(), List.of(id));
    }

    /**
     * Mehrere eigene Avatare auf einmal löschen.
     *
     * @param ids IDs der Avatare
     */
    @DELETE
    @Operation(summary = "Mehrere Avatare löschen",
            description = "Alle oder keiner: Ist ein fremder, unbekannter oder der aktive Avatar dabei, bleibt alles.")
    @APIResponse(responseCode = "204", description = "Gelöscht")
    @APIResponse(responseCode = "400", description = "Keine ID angegeben")
    @APIResponse(responseCode = "404", description = "Ein Avatar ist unbekannt oder gehört jemand anderem")
    @APIResponse(responseCode = "409", description = "Der aktive Avatar ist dabei")
    public void deleteMany(@Parameter(description = "IDs der Avatare, z. B. ?ids=3&ids=5") @QueryParam("ids")
            List<Long> ids) {
        avatars.delete(currentUser.id(), ids == null ? List.of() : ids);
    }
}
