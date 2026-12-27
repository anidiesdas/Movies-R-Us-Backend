package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.Roles;
import de.htw.kbe.gamification.dto.BadgeCategoryAdminResponse;
import de.htw.kbe.gamification.dto.BadgeCategoryOrderRequest;
import de.htw.kbe.gamification.dto.BadgeCategoryRequest;
import de.htw.kbe.gamification.service.BadgeCategoryService;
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
 * Verwaltung der Kategorien von Abzeichen; nur mit der Rolle {@code admin}.
 */
@Path("/api/admin/badge-categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed(Roles.ADMIN)
@Tag(name = "admin", description = "Verwaltung von Meilensteinen, Abzeichen und Cosmetics")
public class BadgeCategoryAdminResource {

    private static final String KEY = "key";

    private final BadgeCategoryService categories;

    /**
     * Erstellt die Resource.
     *
     * @param categories Kategorien
     */
    public BadgeCategoryAdminResource(BadgeCategoryService categories) {
        this.categories = categories;
    }

    /**
     * Alle Kategorien.
     *
     * @return Liste in der Reihenfolge der Anzeige
     */
    @GET
    @Operation(summary = "Kategorien lesen", description = "Auch leere, mit der Anzahl der Meilensteine darin.")
    public List<BadgeCategoryAdminResponse> list() {
        return categories.listForAdmin();
    }

    /**
     * Legt eine Kategorie an.
     *
     * @param request Namen
     * @return {@code 201} mit der Kategorie
     */
    @POST
    @Operation(summary = "Kategorie anlegen", description = "Sie steht am Ende; den Schlüssel vergibt das Backend.")
    @APIResponse(responseCode = "201", description = "Angelegt",
            content = @Content(schema = @Schema(implementation = BadgeCategoryAdminResponse.class)))
    @APIResponse(responseCode = "409", description = "Name schon vergeben")
    public Response create(@Valid @NotNull BadgeCategoryRequest request) {
        BadgeCategoryAdminResponse created = categories.create(request);
        return Response.created(URI.create("/api/admin/badge-categories/" + created.key())).entity(created).build();
    }

    /**
     * Benennt eine Kategorie um.
     *
     * @param key     Schlüssel
     * @param request Namen
     * @return geänderte Kategorie
     */
    @PUT
    @Path("/{key}")
    @Operation(summary = "Kategorie umbenennen", description = "Der Schlüssel bleibt.")
    @APIResponse(responseCode = "404", description = "Kategorie unbekannt")
    @APIResponse(responseCode = "409", description = "Eine andere heißt schon so")
    public BadgeCategoryAdminResponse update(@PathParam(KEY) String key,
            @Valid @NotNull BadgeCategoryRequest request) {
        return categories.update(key, request);
    }

    /**
     * Löscht eine leere Kategorie.
     *
     * @param key Schlüssel
     */
    @DELETE
    @Path("/{key}")
    @Operation(summary = "Kategorie löschen", description = "Nur, wenn kein Meilenstein mehr darin ist.")
    @APIResponse(responseCode = "204", description = "Gelöscht")
    @APIResponse(responseCode = "409", description = "Es sind noch Meilensteine darin")
    public void delete(@PathParam(KEY) String key) {
        categories.delete(key);
    }

    /**
     * Setzt die Reihenfolge.
     *
     * @param request alle Schlüssel in der neuen Reihenfolge
     * @return Liste in der neuen Reihenfolge
     */
    @PUT
    @Path("/order")
    @Operation(summary = "Kategorien sortieren", description = "Erwartet jeden Schlüssel genau einmal.")
    @APIResponse(responseCode = "400", description = "Schlüssel fehlt, doppelt oder unbekannt")
    public List<BadgeCategoryAdminResponse> reorder(@Valid @NotNull BadgeCategoryOrderRequest request) {
        return categories.reorder(request);
    }
}
