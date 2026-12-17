package de.htw.kbe.catalog.client;

import de.htw.kbe.catalog.dto.TmdbGenreList;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbSearchResponse;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * REST-Client für die TMDB-API.
 *
 * <p>Die Basis-URL kommt aus {@code quarkus.rest-client.tmdb.url}, das Token aus
 * {@code moviesrus.tmdb.api-token}. Beides steht nur in {@code application.properties}.
 */
@RegisterRestClient(configKey = "tmdb")
@ClientHeaderParam(name = "Authorization", value = "Bearer ${moviesrus.tmdb.api-token}")
public interface TmdbClient {

    /**
     * Sucht Filme nach Titel.
     *
     * @param query    Suchbegriff
     * @param language Sprache der Antwort, z. B. {@code de-DE}
     * @param page     Seite, beginnt bei 1
     * @return eine Seite mit Treffern
     */
    @GET
    @Path("/search/movie")
    TmdbSearchResponse searchMovies(
            @QueryParam("query") String query,
            @QueryParam("language") String language,
            @QueryParam("page") int page);

    /**
     * Lädt die Details eines Films.
     *
     * @param tmdbId   TMDB-ID des Films
     * @param language Sprache der Antwort, z. B. {@code de-DE}
     * @param append   zusätzliche Daten, z. B. {@code keywords,release_dates}
     * @return die Details des Films
     */
    @GET
    @Path("/movie/{id}")
    TmdbMovieDetails getMovie(
            @PathParam("id") long tmdbId,
            @QueryParam("language") String language,
            @QueryParam("append_to_response") String append);

    /**
     * Lädt alle Filmgenres.
     *
     * @param language Sprache der Antwort, z. B. {@code de-DE}
     * @return alle Genres
     */
    @GET
    @Path("/genre/movie/list")
    TmdbGenreList getGenres(@QueryParam("language") String language);
}
