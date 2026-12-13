package de.htw.kbe.catalog.client;

import de.htw.kbe.catalog.dto.TmdbGenre;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbSearchResponse;
import de.htw.kbe.catalog.entity.MovieEntity;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "tmdb")
@ClientHeaderParam(name = "Authorization",value = "Bearer ${tmdb.api.token}")
public interface TmdbClient {

    @GET
    @Path("/search/movie")
    TmdbSearchResponse searchMovies(
            @QueryParam("query") String query,
            @QueryParam("language") String language,
            @QueryParam("page") int page);

    @GET
    @Path("/movie/{id}")
    TmdbMovieDetails getMovie(
            @PathParam("id") long tmdbId,
            @QueryParam("language") String language,
            @QueryParam("append_to_response") String append);

    @GET
    @Path("/genre/movie/list")
    TmdbGenre getGenres(@QueryParam("language") String language);
}
