package de.htw.kbe.catalog.resource;

import de.htw.kbe.catalog.dto.CollectionResponse;
import de.htw.kbe.catalog.service.CatalogService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Filmreihen mit allen Teilen.
 */
@Path("/api/collections")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "catalog")
public class CollectionResource {

    private final CatalogService catalog;

    /**
     * Erstellt die Resource.
     *
     * @param catalog Katalog
     */
    public CollectionResource(CatalogService catalog) {
        this.catalog = catalog;
    }

    /**
     * Eine Filmreihe mit allen Teilen.
     *
     * @param id ID der Filmreihe
     * @return Filmreihe, Teile nach Erscheinungsdatum
     */
    @GET
    @Path("/{id: \\d+}")
    @Operation(summary = "Filmreihe mit allen Teilen")
    public CollectionResponse get(@PathParam("id") long id) {
        return catalog.getCollection(id);
    }
}
