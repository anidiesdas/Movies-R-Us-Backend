package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.gamification.dto.CosmeticImageData;
import de.htw.kbe.gamification.dto.CosmeticResponse;
import de.htw.kbe.gamification.service.AvatarService;
import de.htw.kbe.gamification.service.CosmeticAdminService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.CacheControl;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.EntityTag;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Alle Cosmetics mit Freischaltstatus und ihre hochgeladenen Bilder.
 */
@Path("/api/cosmetics")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "gamification", description = "Erfahrungspunkte, Level, Spielfeld und Abzeichen")
public class CosmeticResource {

    private static final int ONE_DAY_SECONDS = 24 * 60 * 60;

    private final AvatarService avatars;
    private final CosmeticAdminService cosmetics;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param avatars     Avatare und Cosmetics
     * @param cosmetics   Cosmetics und ihre Bilder
     * @param currentUser angemeldete Person
     */
    public CosmeticResource(AvatarService avatars, CosmeticAdminService cosmetics, CurrentUser currentUser) {
        this.avatars = avatars;
        this.cosmetics = cosmetics;
        this.currentUser = currentUser;
    }

    /**
     * Alle eingeschalteten Cosmetics.
     *
     * @return Liste mit Freischaltstatus
     */
    @GET
    @Operation(summary = "Cosmetics lesen",
            description = "Nur eingeschaltete Teile, nach Ebene und Reihenfolge der Verwaltung. Starter-Set ist "
                    + "immer frei, die übrigen mit ihrem Meilenstein.")
    public List<CosmeticResponse> list() {
        return avatars.cosmetics(currentUser.id());
    }

    /**
     * Hochgeladenes Bild eines Teils. Öffentlich, damit es in {@code <img>} ohne Token lädt.
     *
     * @param key     Schlüssel
     * @param request Anfrage, für {@code If-None-Match}
     * @return Bild oder {@code 304}, wenn der Browser es schon hat
     */
    @GET
    @Path("/{key}/image")
    @PermitAll
    @Produces({"image/webp", "image/png"})
    @Operation(summary = "Bild eines Cosmetics", description = "WebP oder PNG aus der Verwaltung.")
    @APIResponse(responseCode = "200", description = "Bild")
    @APIResponse(responseCode = "404", description = "Teil oder Bild unbekannt")
    public Response image(@PathParam("key") String key, @Context Request request) {
        CosmeticImageData image = cosmetics.image(key);
        EntityTag tag = new EntityTag(String.valueOf(image.updatedAt().toEpochMilli()));
        CacheControl cache = new CacheControl();
        cache.setMaxAge(ONE_DAY_SECONDS);
        Response.ResponseBuilder notModified = request.evaluatePreconditions(tag);
        if (notModified != null) {
            return notModified.cacheControl(cache).build();
        }
        return Response.ok(image.data(), image.contentType()).tag(tag).cacheControl(cache).build();
    }
}
