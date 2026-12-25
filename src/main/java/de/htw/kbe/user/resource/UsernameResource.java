package de.htw.kbe.user.resource;

import de.htw.kbe.user.dto.UsernameAvailabilityResponse;
import de.htw.kbe.user.service.UserService;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Prüfen, ob ein Nutzername frei ist; öffentlich, weil das Registrierungsformular es schon vor dem Konto braucht.
 */
@Path("/api/users/username-available")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
@Tag(name = "user", description = "Eigenes Profil und Konto")
public class UsernameResource {

    private final UserService users;

    /**
     * Erstellt die Resource.
     *
     * @param users Konten
     */
    public UsernameResource(UserService users) {
        this.users = users;
    }

    /**
     * Prüft einen Nutzernamen.
     *
     * @param username gewünschter Nutzername ohne @
     * @return gespeicherte Form und ob sie frei ist
     */
    @GET
    @Operation(summary = "Prüfen, ob ein Nutzername frei ist",
            description = "Nutzernamen sind eindeutig. Erlaubt sind Buchstaben ohne Umlaute, Zahlen, Punkt und "
                    + "Unterstrich (3 bis 30 Zeichen); ungültige Namen gelten als nicht frei.")
    public UsernameAvailabilityResponse check(@QueryParam("username") String username) {
        return new UsernameAvailabilityResponse(UserService.normalizeUsername(username),
                users.isUsernameAvailable(username));
    }
}
