package de.htw.kbe.catalog.client;

import de.htw.kbe.catalog.dto.TmdbCollection;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbMoviePage;
import de.htw.kbe.catalog.dto.TmdbPersonPage;
import de.htw.kbe.catalog.dto.TmdbWatchProviders;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * REST-Client für die TMDB-API.
 *
 * <p>Die Basis-URL kommt aus {@code quarkus.rest-client.tmdb.url}; die Anmeldung übernimmt
 * {@link TmdbAuthFilter}. Nur Services im Modul {@code catalog} verwenden diesen Client.
 */
@RegisterRestClient(configKey = "tmdb")
@RegisterProvider(TmdbAuthFilter.class)
@Path("/")
public interface TmdbClient {

    /**
     * Sucht Filme nach Titel; Erwachsenen-Inhalte sind ausgeschlossen.
     *
     * @param query        Suchbegriff
     * @param language     Sprache der Antwort, z. B. {@code de-DE}
     * @param page         Seite, beginnt bei 1
     * @param includeAdult immer {@code false}
     * @return eine Seite mit Treffern
     */
    @GET
    @Path("search/movie")
    TmdbMoviePage searchMovies(
            @QueryParam("query") String query,
            @QueryParam("language") String language,
            @QueryParam("page") int page,
            @QueryParam("include_adult") boolean includeAdult);

    /**
     * Sucht Personen nach Namen, z. B. aus Schauspiel oder Regie; Erwachsenen-Inhalte sind ausgeschlossen.
     *
     * @param query        Suchbegriff
     * @param language     Sprache der Antwort, z. B. {@code de-DE}
     * @param page         Seite, beginnt bei 1
     * @param includeAdult immer {@code false}
     * @return eine Seite mit Treffern
     */
    @GET
    @Path("search/person")
    TmdbPersonPage searchPeople(
            @QueryParam("query") String query,
            @QueryParam("language") String language,
            @QueryParam("page") int page,
            @QueryParam("include_adult") boolean includeAdult);

    /**
     * Lädt die Details eines Films mit angehängten Daten in einem Aufruf.
     *
     * @param tmdbId         TMDB-ID des Films
     * @param language       Sprache der Antwort, z. B. {@code de-DE}
     * @param append         angehängte Daten, z. B. {@code credits,videos}
     * @param videoLanguages Sprachen der Videos, z. B. {@code de,en,null}
     * @return die Details des Films
     */
    @GET
    @Path("movie/{id}")
    TmdbMovieDetails getMovie(
            @PathParam("id") long tmdbId,
            @QueryParam("language") String language,
            @QueryParam("append_to_response") String append,
            @QueryParam("include_video_language") String videoLanguages);

    /**
     * Filme, die diese Woche im Trend sind.
     *
     * @param language Sprache der Antwort
     * @return erste Seite
     */
    @GET
    @Path("trending/movie/week")
    TmdbMoviePage getTrending(@QueryParam("language") String language);

    /**
     * Eine feste Liste von TMDB, z. B. {@code popular}, {@code top_rated}, {@code upcoming} oder
     * {@code now_playing}.
     *
     * @param list     Name der Liste bei TMDB
     * @param language Sprache der Antwort
     * @param region   Land für Kinostarts als ISO-3166-1-Code
     * @return erste Seite
     */
    @GET
    @Path("movie/{list}")
    TmdbMoviePage getList(
            @PathParam("list") String list,
            @QueryParam("language") String language,
            @QueryParam("region") String region);

    /**
     * Lädt eine Filmreihe mit allen Teilen.
     *
     * @param collectionId ID der Filmreihe
     * @param language     Sprache der Antwort
     * @return die Filmreihe
     */
    @GET
    @Path("collection/{id}")
    TmdbCollection getCollection(@PathParam("id") long collectionId, @QueryParam("language") String language);

    /**
     * Streaming-Anbieter eines Films für alle Länder (Daten von JustWatch).
     *
     * @param tmdbId TMDB-ID des Films
     * @return Anbieter je Land
     */
    @GET
    @Path("movie/{id}/watch/providers")
    TmdbWatchProviders getWatchProviders(@PathParam("id") long tmdbId);

    /**
     * Alle Streaming-Anbieter eines Landes.
     *
     * @param language Sprache der Antwort
     * @param region   Land als ISO-3166-1-Code
     * @return Anbieter
     */
    @GET
    @Path("watch/providers/movie")
    TmdbWatchProviders.ProviderList getProviderCatalog(
            @QueryParam("language") String language,
            @QueryParam("watch_region") String region);
}
