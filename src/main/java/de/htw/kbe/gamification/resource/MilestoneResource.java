package de.htw.kbe.gamification.resource;

import de.htw.kbe.gamification.service.MilestoneAdminService;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Hochgeladene Icons der Meilensteine.
 */
@Path("/api/milestones")
@Tag(name = "gamification", description = "Erfahrungspunkte, Level, Spielfeld und Abzeichen")
public class MilestoneResource {

    private final MilestoneAdminService milestones;

    /**
     * Erstellt die Resource.
     *
     * @param milestones Meilensteine und ihre Icons
     */
    public MilestoneResource(MilestoneAdminService milestones) {
        this.milestones = milestones;
    }

    /**
     * Hochgeladenes Icon eines Meilensteins. Öffentlich, damit es in {@code <img>} ohne Token lädt.
     *
     * @param key     Schlüssel
     * @param request Anfrage, für {@code If-None-Match}
     * @return Icon oder {@code 304}, wenn der Browser es schon hat
     */
    @GET
    @Path("/{key}/image")
    @PermitAll
    @Produces({"image/webp", "image/png"})
    @Operation(summary = "Icon eines Meilensteins", description = "WebP oder PNG aus der Verwaltung.")
    @APIResponse(responseCode = "200", description = "Icon")
    @APIResponse(responseCode = "404", description = "Meilenstein oder Icon unbekannt")
    public Response image(@PathParam("key") String key, @Context Request request) {
        return ImageResponses.of(milestones.image(key), request);
    }
}
