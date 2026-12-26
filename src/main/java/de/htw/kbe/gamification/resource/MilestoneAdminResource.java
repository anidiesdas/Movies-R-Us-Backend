package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.Roles;
import de.htw.kbe.gamification.dto.MilestoneAdminResponse;
import de.htw.kbe.gamification.dto.MilestoneCreateRequest;
import de.htw.kbe.gamification.dto.MilestoneOrderRequest;
import de.htw.kbe.gamification.dto.MilestoneUpdateRequest;
import de.htw.kbe.gamification.service.MilestoneAdminService;
import jakarta.annotation.security.RolesAllowed;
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
 * Verwaltung der Meilensteine; nur mit der Rolle {@code admin}.
 */
@Path("/api/admin/milestones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed(Roles.ADMIN)
@Tag(name = "admin", description = "Verwaltung von Meilensteinen, Abzeichen und Cosmetics")
public class MilestoneAdminResource {

    private static final String KEY = "key";
    private static final String IMAGE_PATH = "/{key}/image";
    private static final String NOT_FOUND = "Meilenstein unbekannt";

    private final MilestoneAdminService milestones;

    /**
     * Erstellt die Resource.
     *
     * @param milestones Verwaltung der Meilensteine
     */
    public MilestoneAdminResource(MilestoneAdminService milestones) {
        this.milestones = milestones;
    }

    /**
     * Alle Meilensteine.
     *
     * @return Liste in der Reihenfolge der Anzeige
     */
    @GET
    @Operation(summary = "Meilensteine lesen", description = "Auch ausgeschaltete, mit Belohnungen und Anzahl.")
    public List<MilestoneAdminResponse> list() {
        return milestones.list();
    }

    /**
     * Legt einen Meilenstein an.
     *
     * @param request Daten
     * @return {@code 201} mit dem Meilenstein
     */
    @POST
    @Operation(summary = "Meilenstein anlegen",
            description = "Mit badgeCategory wird er ein Abzeichen und braucht beide Namen.")
    @APIResponse(responseCode = "201", description = "Angelegt",
            content = @Content(schema = @Schema(implementation = MilestoneAdminResponse.class)))
    @APIResponse(responseCode = "409", description = "Schlüssel schon vergeben")
    public Response create(@Valid @NotNull MilestoneCreateRequest request) {
        MilestoneAdminResponse created = milestones.create(request);
        return Response.created(URI.create("/api/admin/milestones/" + created.key())).entity(created).build();
    }

    /**
     * Ändert einen Meilenstein.
     *
     * @param key     Schlüssel
     * @param request Daten
     * @return geänderter Meilenstein
     */
    @PUT
    @Path("/{key}")
    @Operation(summary = "Meilenstein ändern", description = "Der Schlüssel bleibt.")
    @APIResponse(responseCode = "404", description = NOT_FOUND)
    public MilestoneAdminResponse update(@PathParam(KEY) String key, @Valid @NotNull MilestoneUpdateRequest request) {
        return milestones.update(key, request);
    }

    /**
     * Löscht einen Meilenstein.
     *
     * @param key Schlüssel
     */
    @DELETE
    @Path("/{key}")
    @Operation(summary = "Meilenstein löschen",
            description = "Nur, solange ihn niemand erreicht hat und kein Teil an ihm hängt; sonst ausschalten.")
    @APIResponse(responseCode = "204", description = "Gelöscht")
    @APIResponse(responseCode = "409", description = "Schon erreicht oder mit Teilen verbunden")
    public void delete(@PathParam(KEY) String key) {
        milestones.delete(key);
    }

    /**
     * Setzt die Reihenfolge.
     *
     * @param request alle Schlüssel in der neuen Reihenfolge
     * @return Liste in der neuen Reihenfolge
     */
    @PUT
    @Path("/order")
    @Operation(summary = "Meilensteine sortieren", description = "Erwartet jeden Schlüssel genau einmal.")
    @APIResponse(responseCode = "400", description = "Schlüssel fehlt, doppelt oder unbekannt")
    public List<MilestoneAdminResponse> reorder(@Valid @NotNull MilestoneOrderRequest request) {
        return milestones.reorder(request);
    }

    /**
     * Lädt das Icon eines Meilensteins hoch und ersetzt damit das bisherige.
     *
     * @param key  Schlüssel
     * @param data Bilddaten als WebP oder PNG
     * @return Meilenstein mit neuem Bildpfad
     */
    @PUT
    @Path(IMAGE_PATH)
    @Consumes({"image/webp", "image/png", MediaType.APPLICATION_OCTET_STREAM})
    @Operation(summary = "Icon hochladen",
            description = "WebP oder PNG, höchstens 2 MB; das Format wird an den ersten Bytes erkannt.")
    @APIResponse(responseCode = "400", description = "Zu groß oder kein WebP oder PNG")
    @APIResponse(responseCode = "404", description = NOT_FOUND)
    public MilestoneAdminResponse putImage(@PathParam(KEY) String key, byte[] data) {
        return milestones.putImage(key, data == null ? new byte[0] : data);
    }

    /**
     * Entfernt das hochgeladene Icon.
     *
     * @param key Schlüssel
     */
    @DELETE
    @Path(IMAGE_PATH)
    @Operation(summary = "Icon entfernen", description = "Danach zeigt das Frontend wieder sein eigenes Icon.")
    @APIResponse(responseCode = "204", description = "Entfernt")
    @APIResponse(responseCode = "404", description = "Meilenstein oder Icon unbekannt")
    public void deleteImage(@PathParam(KEY) String key) {
        milestones.deleteImage(key);
    }
}
