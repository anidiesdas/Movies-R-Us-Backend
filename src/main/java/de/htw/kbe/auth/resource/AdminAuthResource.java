package de.htw.kbe.auth.resource;

import de.htw.kbe.auth.dto.AdminTokenResponse;
import de.htw.kbe.auth.dto.AuthLoginRequest;
import de.htw.kbe.auth.service.AdminAuthService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Anmeldung zur Verwaltung mit dem Zugang aus {@code ADMIN_EMAIL} und {@code ADMIN_PASSWORD_HASH}.
 */
@Path("/api/admin/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
@Tag(name = "admin", description = "Verwaltung von Meilensteinen, Abzeichen und Cosmetics")
public class AdminAuthResource {

    private final AdminAuthService adminAuth;

    /**
     * Erstellt die Resource.
     *
     * @param adminAuth Anmeldung zur Verwaltung
     */
    public AdminAuthResource(AdminAuthService adminAuth) {
        this.adminAuth = adminAuth;
    }

    /**
     * Meldet zur Verwaltung an.
     *
     * @param request E-Mail und Passwort
     * @return JWT mit der Rolle {@code admin}
     */
    @POST
    @Path("/login")
    @Operation(summary = "Zur Verwaltung anmelden",
            description = "Ohne ADMIN_EMAIL und ADMIN_PASSWORD_HASH abgeschaltet. Nach 5 Fehlversuchen 15 Minuten "
                    + "gesperrt; die Meldung ist immer gleich.")
    @APIResponse(responseCode = "200", description = "Angemeldet")
    @APIResponse(responseCode = "401", description = "E-Mail oder Passwort falsch")
    public AdminTokenResponse login(@Valid @NotNull AuthLoginRequest request) {
        return adminAuth.login(request);
    }
}
