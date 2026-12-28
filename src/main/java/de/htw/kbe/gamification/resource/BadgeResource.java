package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.gamification.dto.BadgeCategoriesResponse;
import de.htw.kbe.gamification.dto.BadgePinsRequest;
import de.htw.kbe.gamification.dto.BadgeResponse;
import de.htw.kbe.gamification.service.BadgeService;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Eigene Abzeichen mit Fortschritt.
 */
@Path("/api/me/badges")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "gamification", description = "Erfahrungspunkte, Level, Spielfeld und Abzeichen")
public class BadgeResource {

    private final BadgeService badges;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param badges      Abzeichen
     * @param currentUser angemeldete Person
     */
    public BadgeResource(BadgeService badges, CurrentUser currentUser) {
        this.badges = badges;
        this.currentUser = currentUser;
    }

    /**
     * Alle Abzeichen, verdiente und offene, jeweils mit Ziel und bisherigem Stand.
     *
     * @return Abzeichen in fester Reihenfolge
     */
    @GET
    @Operation(summary = "Eigene Abzeichen",
            description = "Alle Abzeichen mit Fortschritt; erreichte werden dabei verliehen. "
                    + "Sie bringen 25 XP, versteckte 50 und die für Level keine.")
    public List<BadgeResponse> list() {
        return badges.list(currentUser.id());
    }

    /**
     * Kategorien der Abzeichen und Anzahl der versteckten, ohne zu verraten, welche es sind.
     *
     * @return Kategorien in der Reihenfolge der Anzeige
     */
    @GET
    @Path("/categories")
    @Operation(summary = "Kategorien der Abzeichen",
            description = "Dazu, wie viele versteckte es insgesamt gibt; deren Namen und Voraussetzungen bleiben "
                    + "geheim, bis man sie erreicht hat.")
    public BadgeCategoriesResponse categories() {
        // nicht personenbezogen, aber wie alles unter /api/me nur mit einem Konto (das Token der Verwaltung: 401)
        currentUser.id();
        return badges.categories();
    }

    /**
     * Abzeichen im Profil anpinnen; ersetzt die bisherige Auswahl.
     *
     * @param request höchstens drei erreichte Abzeichen in der gewünschten Reihenfolge
     * @return alle Abzeichen mit den neuen Plätzen
     */
    @PUT
    @Path("/pins")
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Abzeichen anpinnen",
            description = "Höchstens drei erreichte Abzeichen in der gewünschten Reihenfolge; ersetzt die bisherige "
                    + "Auswahl, eine leere Liste löst alle.")
    public List<BadgeResponse> pin(@Valid @NotNull(message = "Bitte die angepinnten Abzeichen angeben.")
            BadgePinsRequest request) {
        return badges.pin(currentUser.id(), request.keys());
    }
}
