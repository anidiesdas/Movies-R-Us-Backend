package de.htw.kbe.catalog.resource;

import de.htw.kbe.catalog.dto.ProvidersResponse;
import de.htw.kbe.catalog.service.CatalogService;
import jakarta.annotation.security.PermitAll;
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
 * Alle Streamingdienste eines Landes, z. B. für die Auswahl der eigenen Dienste im Profil.
 */
@Path("/api/providers")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
@Tag(name = "catalog")
public class ProviderResource {

    private final CatalogService catalog;

    /**
     * Erstellt die Resource.
     *
     * @param catalog Katalog
     */
    public ProviderResource(CatalogService catalog) {
        this.catalog = catalog;
    }

    /**
     * Alle Streamingdienste eines Landes.
     *
     * @param country Land als ISO-3166-1-Code; ohne Angabe das Standardland
     * @return Anbieter, sortiert nach Bedeutung
     */
    @GET
    @Operation(summary = "Streamingdienste eines Landes", description = "Daten von JustWatch.")
    public List<ProvidersResponse.Provider> list(
            @Parameter(description = "Land, z. B. DE", example = "DE") @QueryParam("country") String country) {
        return catalog.getProviderCatalog(country);
    }
}
