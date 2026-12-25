package de.htw.kbe.user.resource;

import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.user.dto.UserDeleteRequest;
import de.htw.kbe.user.dto.UserPasswordRequest;
import de.htw.kbe.user.dto.UserResponse;
import de.htw.kbe.user.dto.UserUpdateRequest;
import de.htw.kbe.user.service.UserService;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Das eigene Konto: Profil, Passwort und Löschen.
 */
@Path("/api/me")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "user", description = "Eigenes Profil und Konto")
public class UserResource {

    private final UserService users;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param users       Konten
     * @param currentUser angemeldete Person
     */
    public UserResource(UserService users, CurrentUser currentUser) {
        this.users = users;
        this.currentUser = currentUser;
    }

    /**
     * Das eigene Profil.
     *
     * @return Profil
     */
    @GET
    @Operation(summary = "Eigenes Profil lesen")
    public UserResponse get() {
        return users.getProfile(currentUser.id());
    }

    /**
     * Profil ändern.
     *
     * @param request neue Werte
     * @return geändertes Profil
     */
    @PUT
    @Operation(summary = "Nutzername, Land und eigene Streamingdienste ändern",
            description = "409, wenn eine andere Person den Nutzernamen schon hat.")
    public UserResponse update(@Valid @NotNull UserUpdateRequest request) {
        return users.updateProfile(currentUser.id(), request);
    }

    /**
     * Passwort ändern; danach sind alle Sitzungen beendet.
     *
     * @param request bisheriges und neues Passwort
     */
    @PUT
    @Path("/password")
    @Operation(summary = "Passwort ändern", description = "Beendet alle Sitzungen auf allen Geräten.")
    @APIResponse(responseCode = "204", description = "Passwort geändert")
    public void changePassword(@Valid @NotNull UserPasswordRequest request) {
        users.changePassword(currentUser.id(), request.currentPassword(), request.newPassword());
    }

    /**
     * Konto und alle eigenen Daten löschen.
     *
     * @param request Passwort zur Bestätigung
     */
    @DELETE
    @Operation(summary = "Konto mit allen Daten löschen",
            description = "Das Passwort wird zur Bestätigung im Body erwartet. Gruppen, in denen die Person "
                    + "letzte Admin war, bekommen eine neue Admin; leere Gruppen werden gelöscht.")
    @RequestBody(required = true)
    @APIResponse(responseCode = "204", description = "Konto gelöscht")
    public void delete(@Valid @NotNull UserDeleteRequest request) {
        users.deleteAccount(currentUser.id(), request.password());
    }
}
