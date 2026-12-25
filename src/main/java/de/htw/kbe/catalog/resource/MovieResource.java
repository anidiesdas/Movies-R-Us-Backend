package de.htw.kbe.catalog.resource;

import de.htw.kbe.catalog.dto.MovieDetailResponse;
import de.htw.kbe.catalog.dto.MovieListType;
import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import de.htw.kbe.catalog.dto.ProvidersResponse;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.dto.PageResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Filme suchen, Startseiten-Listen und Details eines Films (Daten von TMDB).
 */
@Path("/api/movies")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
@Tag(name = "catalog", description = "Filme, Filmreihen, Personen und Streaming-Anbieter (Daten von TMDB)")
public class MovieResource {

    private final CatalogService catalog;

    /**
     * Erstellt die Resource.
     *
     * @param catalog Katalog
     */
    public MovieResource(CatalogService catalog) {
        this.catalog = catalog;
    }

    /**
     * Sucht Filme nach Titel.
     *
     * @param query Suchbegriff, ab 2 Zeichen
     * @param page  Seite, beginnt bei 0
     * @return eine Seite mit Treffern
     */
    @GET
    @Path("/search")
    @Operation(summary = "Filme suchen",
            description = "Suchbegriffe unter 2 Zeichen liefern eine leere Seite. Erwachsenen-Inhalte sind "
                    + "ausgeschlossen. Eine Seite hat 20 Filme.")
    public PageResponse<MovieSummaryResponse> search(
            @Parameter(description = "Suchbegriff", example = "Interstellar") @QueryParam("q") String query,
            @Parameter(description = "Seite, beginnt bei 0") @QueryParam("page") @DefaultValue("0") int page) {
        return catalog.search(query, page);
    }

    /**
     * Eine feste Filmliste für die Startseite.
     *
     * @param list Name der Liste
     * @return Filme der Liste
     */
    @GET
    @Path("/lists/{list}")
    @Operation(summary = "Filmliste für die Startseite",
            description = "Erlaubt sind trending, popular, top-rated, upcoming und now-playing.")
    public List<MovieSummaryResponse> list(
            @Parameter(description = "Name der Liste", example = "trending") @PathParam("list") String list) {
        MovieListType type = MovieListType.fromPath(list).orElseThrow(() -> new InvalidInputException(
                "Diese Liste gibt es nicht. Erlaubt sind trending, popular, top-rated, upcoming und now-playing."));
        return catalog.list(type);
    }

    /**
     * Details eines Films.
     *
     * @param tmdbId TMDB-ID
     * @return Details mit Besetzung, Trailern und Filmreihe
     */
    @GET
    @Path("/{tmdbId: \\d+}")
    @Operation(summary = "Details eines Films",
            description = "Mit Besetzung, Regie, Trailern, Altersfreigabe und Filmreihe. Ist TMDB nicht "
                    + "erreichbar, kommt der letzte gespeicherte Stand mit stale = true.")
    public MovieDetailResponse get(@PathParam("tmdbId") long tmdbId) {
        return catalog.getMovie(tmdbId);
    }

    /**
     * Trailer eines Films.
     *
     * @param tmdbId TMDB-ID
     * @return Videos auf YouTube, der beste zuerst
     */
    @GET
    @Path("/{tmdbId: \\d+}/videos")
    @Operation(summary = "Trailer eines Films", description = "YouTube-Schlüssel für youtube-nocookie.com.")
    public List<MovieDetailResponse.Video> videos(@PathParam("tmdbId") long tmdbId) {
        return catalog.getVideos(tmdbId);
    }

    /**
     * Streaming-Anbieter eines Films in einem Land.
     *
     * @param tmdbId  TMDB-ID
     * @param country Land als ISO-3166-1-Code; ohne Angabe das Standardland
     * @return Anbieter mit Liste aller Länder, in denen der Film läuft
     */
    @GET
    @Path("/{tmdbId: \\d+}/providers")
    @Operation(summary = "Streaming-Anbieter eines Films",
            description = "Daten von JustWatch, Quellenangabe im Feld attribution ist Pflicht.")
    public ProvidersResponse providers(
            @PathParam("tmdbId") long tmdbId,
            @Parameter(description = "Land, z. B. DE oder US", example = "DE") @QueryParam("country") String country) {
        return catalog.getProviders(tmdbId, country);
    }
}
