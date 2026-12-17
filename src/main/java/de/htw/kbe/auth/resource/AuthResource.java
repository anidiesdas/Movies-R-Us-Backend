package de.htw.kbe.auth.resource;

import de.htw.kbe.auth.dto.AuthLoginRequest;
import de.htw.kbe.auth.dto.AuthRefreshRequest;
import de.htw.kbe.auth.dto.AuthRegisterRequest;
import de.htw.kbe.auth.dto.AuthTokenResponse;
import de.htw.kbe.auth.service.AuthService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Registrierung, Anmeldung, Erneuerung der Sitzung und Abmeldung. Ohne JWT aufrufbar.
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
@Tag(name = "auth", description = "Konto anlegen, anmelden und abmelden")
public class AuthResource {

    private final AuthService auth;

    /**
     * Erstellt die Resource.
     *
     * @param auth Anmeldung
     */
    public AuthResource(AuthService auth) {
        this.auth = auth;
    }

    /**
     * Legt ein Konto an und meldet direkt an.
     *
     * @param request E-Mail, Passwort und Anzeigename
     * @return {@code 201} mit Tokens und Profil, {@code Location} zeigt auf {@code /api/me}
     */
    @POST
    @Path("/register")
    @Operation(summary = "Konto anlegen", description = "Passwort 10 bis 128 Zeichen; meldet direkt an.")
    @APIResponse(responseCode = "201", description = "Konto angelegt",
            content = @Content(schema = @Schema(implementation = AuthTokenResponse.class)))
    @APIResponse(responseCode = "409", description = "E-Mail-Adresse schon vergeben")
    public Response register(@Valid @NotNull AuthRegisterRequest request) {
        return Response.created(URI.create("/api/me")).entity(auth.register(request)).build();
    }

    /**
     * Meldet an.
     *
     * @param request E-Mail und Passwort
     * @return Tokens und Profil
     */
    @POST
    @Path("/login")
    @Operation(summary = "Anmelden",
            description = "Nach 5 Fehlversuchen ist das Konto 15 Minuten gesperrt. Die Meldung ist immer gleich.")
    @APIResponse(responseCode = "401", description = "E-Mail oder Passwort falsch")
    public AuthTokenResponse login(@Valid @NotNull AuthLoginRequest request) {
        return auth.login(request);
    }

    /**
     * Erneuert die Sitzung; das alte Refresh-Token ist danach ungültig.
     *
     * @param request Refresh-Token
     * @return neue Tokens und Profil
     */
    @POST
    @Path("/refresh")
    @Operation(summary = "Sitzung erneuern", description = "Liefert ein neues JWT und ein neues Refresh-Token.")
    @APIResponse(responseCode = "401", description = "Refresh-Token ungültig oder abgelaufen")
    public AuthTokenResponse refresh(@Valid @NotNull AuthRefreshRequest request) {
        return auth.refresh(request.refreshToken());
    }

    /**
     * Meldet ab.
     *
     * @param request    Refresh-Token dieses Geräts
     * @param allDevices {@code true}, um alle Sitzungen zu beenden
     */
    @POST
    @Path("/logout")
    @Operation(summary = "Abmelden", description = "Mit all=true auf allen Geräten.")
    @APIResponse(responseCode = "204", description = "Abgemeldet")
    public void logout(
            @Valid @NotNull AuthRefreshRequest request,
            @Parameter(description = "Auf allen Geräten abmelden") @QueryParam("all") @DefaultValue("false")
            boolean allDevices) {
        auth.logout(request.refreshToken(), allDevices);
    }
}
