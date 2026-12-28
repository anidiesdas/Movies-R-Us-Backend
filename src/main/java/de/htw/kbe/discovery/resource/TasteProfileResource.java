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
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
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
            description = "Aus Bewertungen, gesehenen Filmen und Watchlist; abgebrochene Filme zählen nicht. "
                    + "Nur für die Person "
                    + "selbst. Eine Bewertung zählt (Punkte − 5) / 5; ältere Einträge zählen weniger "
                    + "(Halbwertszeit 180 Tage).")
    @APIResponse(responseCode = "200", description = "Profil neu berechnet und gespeichert",
            content = @Content(schema = @Schema(implementation = TasteProfileResponse.class)))
    @APIResponse(responseCode = "401", description = "Nicht angemeldet")
    @APIResponse(responseCode = "404", description = "Konto gibt es nicht mehr")
    public TasteProfileResponse get() {
        return profiles.profile(currentUser.id());
    }
}
