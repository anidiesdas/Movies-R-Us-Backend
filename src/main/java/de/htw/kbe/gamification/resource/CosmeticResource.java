package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.gamification.dto.CosmeticResponse;
import de.htw.kbe.gamification.service.AvatarService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Alle Cosmetics mit Freischaltstatus.
 */
@Path("/api/cosmetics")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "gamification", description = "Erfahrungspunkte, Level, Spielfeld und Abzeichen")
public class CosmeticResource {

    private final AvatarService avatars;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param avatars     Avatare und Cosmetics
     * @param currentUser angemeldete Person
     */
    public CosmeticResource(AvatarService avatars, CurrentUser currentUser) {
        this.avatars = avatars;
        this.currentUser = currentUser;
    }

    /**
     * Alle Cosmetics.
     *
     * @return Liste mit Freischaltstatus
     */
    @GET
    @Operation(summary = "Cosmetics lesen",
            description = "Starter-Set ist immer frei, Level-Belohnungen ab ihrem Level.")
    public List<CosmeticResponse> list() {
        return avatars.cosmetics(currentUser.id());
    }
}
