package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.gamification.dto.ProgressResponse;
import de.htw.kbe.gamification.service.XpService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Eigener Fortschritt: Erfahrungspunkte, Level und Spielfeld.
 */
@Path("/api/me/progress")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "gamification", description = "Erfahrungspunkte, Level, Spielfeld und Abzeichen")
public class ProgressResource {

    private final XpService xp;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param xp          Erfahrungspunkte
     * @param currentUser angemeldete Person
     */
    public ProgressResource(XpService xp, CurrentUser currentUser) {
        this.xp = xp;
        this.currentUser = currentUser;
    }

    /**
     * Eigener Fortschritt.
     *
     * @return XP, Level, Welt und Feld
     */
    @GET
    @Operation(summary = "Eigenen Fortschritt lesen",
            description = "Jeder Aufstieg kostet 3 % mehr XP als der vorige; alle zehn Level beginnt eine neue Welt.")
    public ProgressResponse get() {
        return xp.progress(currentUser.id());
    }
}
