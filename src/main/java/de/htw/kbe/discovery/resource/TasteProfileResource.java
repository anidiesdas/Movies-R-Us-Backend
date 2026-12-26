package de.htw.kbe.discovery.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.discovery.dto.TasteProfileResponse;
import de.htw.kbe.discovery.service.TasteProfileService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Eigenes Geschmacksprofil.
 */
@Path("/api/me/taste-profile")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "discovery", description = "Geschmacksprofil, Swipes, Duelle und Vorschläge")
public class TasteProfileResource {

    private final TasteProfileService profiles;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param profiles    Geschmacksprofile
     * @param currentUser angemeldete Person
     */
    public TasteProfileResource(TasteProfileService profiles, CurrentUser currentUser) {
        this.profiles = profiles;
        this.currentUser = currentUser;
    }

    /**
     * Eigenes Geschmacksprofil, frisch aus der Filmliste berechnet.
     *
     * @return stärkste Merkmale je Art
     */
    @GET
    @Operation(summary = "Eigenes Geschmacksprofil",
            description = "Aus Bewertungen, gesehenen Filmen, Watchlist und abgebrochenen Filmen; nur für die Person "
                    + "selbst. Ältere Einträge zählen weniger (Halbwertszeit 180 Tage).")
    public TasteProfileResponse get() {
        return profiles.profile(currentUser.id());
    }
}
