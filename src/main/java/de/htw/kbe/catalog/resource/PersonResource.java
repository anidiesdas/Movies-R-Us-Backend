package de.htw.kbe.catalog.resource;

import de.htw.kbe.catalog.dto.PersonSummaryResponse;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.dto.PageResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Personen aus Film und Fernsehen, z. B. Schauspiel und Regie. Wie der übrige Katalog ohne Anmeldung.
 */
@Path("/api/people")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
@Tag(name = "catalog")
public class PersonResource {

    private final CatalogService catalog;

    /**
     * Erstellt die Resource.
     *
     * @param catalog Katalog
     */
    public PersonResource(CatalogService catalog) {
        this.catalog = catalog;
    }

    /**
     * Sucht Personen nach Namen.
     *
     * @param query Suchbegriff, ab 2 Zeichen
     * @param page  Seite, beginnt bei 0
     * @return eine Seite mit Treffern
     */
    @GET
    @Path("/search")
    @Operation(summary = "Personen suchen",
            description = "Schauspiel, Regie und weitere Bereiche von TMDB. Suchbegriffe unter 2 Zeichen liefern "
                    + "eine leere Seite. Je Person bis zu drei bekannte Filme.")
    public PageResponse<PersonSummaryResponse> search(
            @Parameter(description = "Suchbegriff", example = "Nolan") @QueryParam("q") String query,
            @Parameter(description = "Seite, beginnt bei 0") @QueryParam("page") @DefaultValue("0") int page) {
        return catalog.searchPeople(query, page);
    }
}
