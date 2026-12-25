package de.htw.kbe.user.resource;

import de.htw.kbe.user.dto.UserSummaryResponse;
import de.htw.kbe.user.service.UserService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Andere Personen über ihren Nutzernamen finden. Nur angemeldet, damit niemand die Namen anonym abgreift.
 */
@Path("/api/users/search")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "user", description = "Eigenes Profil und Konto")
public class UserSearchResource {

    private final UserService users;

    /**
     * Erstellt die Resource.
     *
     * @param users Konten
     */
    public UserSearchResource(UserService users) {
        this.users = users;
    }

    /**
     * Sucht Personen nach Nutzernamen.
     *
     * @param query Suchbegriff, mit oder ohne @
     * @return bis zu 20 Treffer
     */
    @GET
    @Operation(summary = "Personen nach Nutzernamen suchen",
            description = "Findet Nutzernamen, die den Begriff enthalten; Namen mit diesem Anfang zuerst. Unter 2 "
                    + "Zeichen oder mit unerlaubten Zeichen eine leere Liste. Liefert nur Nutzernamen, keine E-Mail.")
    public List<UserSummaryResponse> search(
            @Parameter(description = "Suchbegriff", example = "ani") @QueryParam("q") String query) {
        return users.searchUsers(query);
    }
}
