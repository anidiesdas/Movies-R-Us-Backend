package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.Roles;
import de.htw.kbe.gamification.dto.CosmeticAdminResponse;
import de.htw.kbe.gamification.dto.CosmeticCreateRequest;
import de.htw.kbe.gamification.dto.CosmeticOrderRequest;
import de.htw.kbe.gamification.dto.CosmeticUpdateRequest;
import de.htw.kbe.gamification.service.CosmeticAdminService;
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
 * Verwaltung der Cosmetics; nur mit der Rolle {@code admin}.
 */
@Path("/api/admin/cosmetics")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed(Roles.ADMIN)
@Tag(name = "admin", description = "Verwaltung von Meilensteinen, Abzeichen und Cosmetics")
public class CosmeticAdminResource {

    private static final String KEY = "key";
    private static final String KEY_PATH = "/{key}";
    private static final String IMAGE_PATH = "/{key}/image";
    private static final String NOT_FOUND = "Teil unbekannt";

    private final CosmeticAdminService cosmetics;

    /**
     * Erstellt die Resource.
     *
     * @param cosmetics Verwaltung der Cosmetics
     */
    public CosmeticAdminResource(CosmeticAdminService cosmetics) {
        this.cosmetics = cosmetics;
    }

    /**
     * Alle Cosmetics.
     *
     * @return Liste nach Ebene und Reihenfolge
     */
    @GET
    @Operation(summary = "Cosmetics verwalten", description = "Auch ausgeschaltete Teile.")
    public List<CosmeticAdminResponse> list() {
        return cosmetics.list();
    }

    /**
     * Legt ein Teil an.
     *
     * @param request Daten
     * @return {@code 201} mit dem Teil
     */
    @POST
    @Operation(summary = "Cosmetic anlegen",
            description = "Landet am Ende seiner Ebene. Bei unlockType MILESTONE ist milestoneKey Pflicht.")
    @APIResponse(responseCode = "201", description = "Angelegt",
            content = @Content(schema = @Schema(implementation = CosmeticAdminResponse.class)))
    @APIResponse(responseCode = "409", description = "Schlüssel schon vergeben")
    public Response create(@Valid @NotNull CosmeticCreateRequest request) {
        CosmeticAdminResponse created = cosmetics.create(request);
        return Response.created(URI.create("/api/admin/cosmetics/" + created.key())).entity(created).build();
    }

    /**
     * Ändert ein Teil, z. B. um es an- oder auszuschalten oder mit einem Meilenstein zu verbinden.
     *
     * @param key     Schlüssel
     * @param request Daten
     * @return geändertes Teil
     */
    @PUT
    @Path(KEY_PATH)
    @Operation(summary = "Cosmetic ändern", description = "Schlüssel und Ebene bleiben.")
    @APIResponse(responseCode = "404", description = NOT_FOUND)
    public CosmeticAdminResponse update(@PathParam(KEY) String key, @Valid @NotNull CosmeticUpdateRequest request) {
        return cosmetics.update(key, request);
    }

    /**
     * Setzt die Reihenfolge einer Ebene.
     *
     * @param request Ebene und alle ihre Schlüssel in der neuen Reihenfolge
     * @return alle Cosmetics
     */
    @PUT
    @Path("/order")
    @Operation(summary = "Cosmetics sortieren", description = "Erwartet jeden Schlüssel der Ebene genau einmal.")
    @APIResponse(responseCode = "400", description = "Schlüssel fehlt, doppelt oder aus einer anderen Ebene")
    public List<CosmeticAdminResponse> reorder(@Valid @NotNull CosmeticOrderRequest request) {
        return cosmetics.reorder(request);
    }

    /**
     * Lädt das Bild eines Teils hoch.
     *
     * @param key  Schlüssel
     * @param data Bilddaten als WebP oder PNG
     * @return Teil mit neuem Bildpfad
     */
    @PUT
    @Path(IMAGE_PATH)
    @Consumes({"image/webp", "image/png", MediaType.APPLICATION_OCTET_STREAM})
    @Operation(summary = "Bild hochladen",
            description = "WebP oder PNG, höchstens 2 MB; das Format wird an den ersten Bytes erkannt.")
    @APIResponse(responseCode = "400", description = "Zu groß oder kein WebP oder PNG")
    @APIResponse(responseCode = "404", description = NOT_FOUND)
    public CosmeticAdminResponse putImage(@PathParam(KEY) String key, byte[] data) {
        return cosmetics.putImage(key, data == null ? new byte[0] : data);
    }

    /**
     * Entfernt das Bild eines Teils.
     *
     * @param key Schlüssel
     */
    @DELETE
    @Path(IMAGE_PATH)
    @Operation(summary = "Bild entfernen", description = "Danach zeichnet das Frontend wieder sein eigenes Bild.")
    @APIResponse(responseCode = "204", description = "Entfernt")
    @APIResponse(responseCode = "404", description = "Teil oder Bild unbekannt")
    public void deleteImage(@PathParam(KEY) String key) {
        cosmetics.deleteImage(key);
    }
}
