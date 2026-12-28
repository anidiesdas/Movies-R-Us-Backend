package de.htw.kbe.gamification.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.gamification.dto.AvatarRequest;
import de.htw.kbe.gamification.dto.AvatarResponse;
import de.htw.kbe.gamification.service.AvatarService;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Aktiver Avatar (Profilbild): lesen und zusammenstellen. Mehrere Avatare verwaltet {@link AvatarsResource}.
 */
@Path("/api/me/avatar")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "gamification", description = "Erfahrungspunkte, Level, Spielfeld und Abzeichen")
public class AvatarResource {

    private final AvatarService avatars;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param avatars     Avatare
     * @param currentUser angemeldete Person
     */
    public AvatarResource(AvatarService avatars, CurrentUser currentUser) {
        this.avatars = avatars;
        this.currentUser = currentUser;
    }

    /**
     * Eigener Avatar.
     *
     * @return Teile je Kategorie
     */
    @GET
    @Operation(summary = "Aktiven Avatar lesen",
            description = "Das Profilbild; 404, solange noch kein Avatar gespeichert ist.")
    public AvatarResponse get() {
        return avatars.get(currentUser.id());
    }

    /**
     * Avatar speichern.
     *
     * @param request Teile je Kategorie
     * @return gespeicherter Avatar mit den gutgeschriebenen Punkten
     */
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Aktiven Avatar zusammenstellen",
            description = "Ändert das Profilbild, ohne Avatar entsteht der erste. Ein Teil je Kategorie, Zubehör "
                    + "freiwillig. Nur freigeschaltete Teile; der erste Avatar bringt einmalig 25 XP (xpAwarded).")
    public AvatarResponse put(@Valid @NotNull AvatarRequest request) {
        return avatars.save(currentUser.id(), request);
    }
}
