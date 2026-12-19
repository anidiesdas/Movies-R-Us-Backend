package de.htw.kbe.entry.resource;

import de.htw.kbe.common.dto.PageResponse;
import de.htw.kbe.common.security.CurrentUser;
import de.htw.kbe.entry.dto.CollectionWatchedRequest;
import de.htw.kbe.entry.dto.CollectionWatchedResponse;
import de.htw.kbe.entry.dto.EntryCreateRequest;
import de.htw.kbe.entry.dto.EntryResponse;
import de.htw.kbe.entry.dto.EntryRewatchRequest;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.EntryUpdateRequest;
import de.htw.kbe.entry.service.EntryService;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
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
 * Eigene Filmliste: gesehene Filme und Watchlist, jeweils mit Zeitpunkt. Fremde Einträge antworten mit
 * {@code 404}.
 */
@Path("/api/me/entries")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "entry", description = "Eigene Filmliste: gesehen, Watchlist, abgebrochen")
public class EntryResource {

    private final EntryService entries;
    private final CurrentUser currentUser;

    /**
     * Erstellt die Resource.
     *
     * @param entries     Filmliste
     * @param currentUser angemeldete Person
     */
    public EntryResource(EntryService entries, CurrentUser currentUser) {
        this.entries = entries;
        this.currentUser = currentUser;
    }

    /**
     * Eigene Einträge.
     *
     * @param status nur dieser Status
     * @param tmdbId nur der Eintrag zu diesem Film
     * @param page   Seite
     * @param size   Größe der Seite
     * @return Seite mit Einträgen, neueste zuerst
     */
    @GET
    @Operation(summary = "Eigene Einträge lesen",
            description = "Neueste zuerst: gesehene Filme nach Gesehen-Zeitpunkt, alle anderen nach dem Zeitpunkt "
                    + "des Speicherns. Mit tmdbId kommt höchstens ein Eintrag zurück.")
    public PageResponse<EntryResponse> list(
            @Parameter(description = "Nur dieser Status") @QueryParam("status") EntryStatus status,
            @Parameter(description = "Nur der Eintrag zu diesem Film") @QueryParam("tmdbId") Long tmdbId,
            @Parameter(description = "Seite, beginnt bei 0") @QueryParam("page") @DefaultValue("0") int page,
            @Parameter(description = "Größe der Seite, Standard 20, höchstens 100") @QueryParam("size") Integer size) {
        return entries.list(currentUser.id(), status, tmdbId, page, size);
    }

    /**
     * Ein eigener Eintrag.
     *
     * @param id ID des Eintrags
     * @return Eintrag
     */
    @GET
    @Path("/{id: \\d+}")
    @Operation(summary = "Eigenen Eintrag lesen")
    @APIResponse(responseCode = "404", description = "Kein eigener Eintrag mit dieser ID")
    public EntryResponse get(@PathParam("id") long id) {
        return entries.get(currentUser.id(), id);
    }

    /**
     * Film eintragen.
     *
     * @param request Film und Status
     * @return {@code 201} mit dem Eintrag
     */
    @POST
    @Operation(summary = "Film eintragen",
            description = "Als gesehen, auf die Watchlist oder abgebrochen. Ohne watchedAt gilt bei gesehenen Filmen "
                    + "der Zeitpunkt des Speicherns.")
    @APIResponse(responseCode = "201", description = "Eingetragen",
            content = @Content(schema = @Schema(implementation = EntryResponse.class)))
    @APIResponse(responseCode = "400", description = "Bewertung oder Zeitpunkt ungültig")
    @APIResponse(responseCode = "404", description = "TMDB kennt den Film nicht")
    @APIResponse(responseCode = "409", description = "Film ist schon in der Liste")
    @APIResponse(responseCode = "503", description = "TMDB nicht erreichbar")
    public Response create(@Valid @NotNull EntryCreateRequest request) {
        EntryResponse entry = entries.create(currentUser.id(), request);
        return Response.created(URI.create("/api/me/entries/" + entry.id())).entity(entry).build();
    }

    /**
     * Eintrag ändern.
     *
     * @param id      ID des Eintrags
     * @param request neue Werte mit Version
     * @return geänderter Eintrag
     */
    @PUT
    @Path("/{id: \\d+}")
    @Operation(summary = "Eintrag ändern",
            description = "Ersetzt Status, Bewertung, Zeitpunkt und Tags. Von der Watchlist auf gesehen bleibt es "
                    + "derselbe Eintrag.")
    @APIResponse(responseCode = "404", description = "Kein eigener Eintrag mit dieser ID")
    @APIResponse(responseCode = "409", description = "Inzwischen auf einem anderen Gerät geändert")
    public EntryResponse update(@PathParam("id") long id, @Valid @NotNull EntryUpdateRequest request) {
        return entries.update(currentUser.id(), id, request);
    }

    /**
     * Schon gesehenen Film nochmal gesehen.
     *
     * @param id      ID des Eintrags
     * @param request Zeitpunkt und Version
     * @return geänderter Eintrag
     */
    @POST
    @Path("/{id: \\d+}/rewatch")
    @Operation(summary = "Film nochmal gesehen",
            description = "Zählt rewatchCount hoch und setzt watchedAt auf das letzte Schauen. Es bleibt ein "
                    + "Eintrag; erneutes Sehen bringt keine Erfahrungspunkte für das Eintragen.")
    @APIResponse(responseCode = "400", description = "Film ist nicht als gesehen eingetragen oder Zeitpunkt "
            + "in der Zukunft")
    @APIResponse(responseCode = "404", description = "Kein eigener Eintrag mit dieser ID")
    @APIResponse(responseCode = "409", description = "Inzwischen geändert (z. B. doppelter Klick)")
    public EntryResponse rewatch(@PathParam("id") long id, @Valid @NotNull EntryRewatchRequest request) {
        return entries.rewatch(currentUser.id(), id, request);
    }

    /**
     * Ganze Filmreihe als gesehen markieren.
     *
     * @param request Filmreihe und optional Zeitpunkt
     * @return Zählung und Einträge der Teile
     */
    @POST
    @Path("/collection")
    @Operation(summary = "Filmreihe als gesehen markieren",
            description = "Ein Eintrag je erschienenem Teil. Vorhandene Einträge werden nicht doppelt angelegt: "
                    + "Watchlist wechselt auf gesehen, schon gesehene bleiben unverändert.")
    @APIResponse(responseCode = "400", description = "Zeitpunkt in der Zukunft")
    @APIResponse(responseCode = "404", description = "TMDB kennt die Filmreihe nicht")
    @APIResponse(responseCode = "503", description = "TMDB nicht erreichbar")
    public CollectionWatchedResponse markCollectionWatched(@Valid @NotNull CollectionWatchedRequest request) {
        return entries.markCollectionWatched(currentUser.id(), request);
    }

    /**
     * Eintrag löschen.
     *
     * @param id ID des Eintrags
     */
    @DELETE
    @Path("/{id: \\d+}")
    @Operation(summary = "Eintrag löschen")
    @APIResponse(responseCode = "204", description = "Gelöscht")
    @APIResponse(responseCode = "404", description = "Kein eigener Eintrag mit dieser ID")
    public void delete(@PathParam("id") long id) {
        entries.delete(currentUser.id(), id);
    }
}
