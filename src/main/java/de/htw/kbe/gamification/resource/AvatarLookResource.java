package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.gamification.dto.AvatarLookRequest;
import de.htw.kbe.gamification.dto.AvatarLookResponse;
import de.htw.kbe.gamification.service.AvatarLookService;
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
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Gespeicherte Outfits des eigenen Avatars.
 */
@Path(AvatarLookResource.PATH)
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "gamification", description = "Erfahrungspunkte, Level, Spielfeld und Abzeichen")
public class AvatarLookResource {

    static final String PATH = "/api/me/avatar/looks";

    private final AvatarLookService looks;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param looks       gespeicherte Outfits
     * @param currentUser angemeldete Person
     */
    public AvatarLookResource(AvatarLookService looks, CurrentUser currentUser) {
        this.looks = looks;
        this.currentUser = currentUser;
    }

    /**
     * Eigene Outfits.
     *
     * @return Outfits, neueste zuerst
     */
    @GET
    @Operation(summary = "Gespeicherte Outfits lesen", description = "Neueste zuerst.")
    public List<AvatarLookResponse> list() {
        return looks.list(currentUser.id());
    }

    /**
     * Outfit speichern.
     *
     * @param request Name, Teile und Haarfarbe
     * @return {@code 201} mit dem Outfit
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Outfit speichern",
            description = "Haare, Kleidung, Schuhe und Zubehör mit Haarfarbe; nur die Kleidung ist Pflicht (ohne "
                    + "Frisur eine Glatze). Nur freigeschaltete Teile. Angezogen wird im Frontend und mit "
                    + "PUT /api/me/avatar gespeichert.")
    @APIResponse(responseCode = "201", description = "Gespeichert",
            content = @Content(schema = @Schema(implementation = AvatarLookResponse.class)))
    @APIResponse(responseCode = "400", description = "Fremde Kategorie, Kleidung fehlt, Teil gesperrt")
    @APIResponse(responseCode = "409", description = "Höchstzahl gespeicherter Outfits erreicht")
    public Response create(@Valid @NotNull AvatarLookRequest request) {
        AvatarLookResponse look = looks.create(currentUser.id(), request);
        return Response.created(URI.create(PATH + "/" + look.id())).entity(look).build();
    }

    /**
     * Outfit löschen.
     *
     * @param id ID des Outfits
     */
    @DELETE
    @Path("/{id: \\d+}")
    @Operation(summary = "Outfit löschen")
    @APIResponse(responseCode = "204", description = "Gelöscht")
    @APIResponse(responseCode = "404", description = "Kein eigenes Outfit mit dieser ID")
    public void delete(@PathParam("id") long id) {
        looks.delete(currentUser.id(), id);
    }
}
