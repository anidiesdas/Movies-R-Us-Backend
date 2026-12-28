package de.htw.kbe.common.resource;

import de.htw.kbe.common.dto.StatusResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.time.Clock;
import java.time.Instant;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Zeigt dem Frontend, dass das Backend erreichbar ist. Ohne Anmeldung aufrufbar.
 */
@Path("/api/status")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "System")
@PermitAll
public class StatusResource {

    private static final String NAME = "Movies \"R\" Us";

    private final String version;
    private final Clock clock;

    /**
     * Erstellt die Resource; Quarkus übergibt die Version aus der {@code pom.xml}.
     *
     * @param version Version der Anwendung
     */
    public StatusResource(
            @ConfigProperty(name = "quarkus.application.version", defaultValue = "dev")
            String version) {
        this.version = version;
        this.clock = Clock.systemUTC();
    }

    /**
     * Liefert Name, Version und Serverzeit.
     *
     * @return Status des Backends
     */
    @GET
    @Operation(summary = "Prüft, ob das Backend erreichbar ist")
    public StatusResponse status() {
        return new StatusResponse(NAME, version, Instant.now(clock));
    }
}
